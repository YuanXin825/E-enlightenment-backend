package com.zlw.eenlightenmentbackend.modules.course.service;

import com.zlw.eenlightenmentbackend.modules.course.model.dto.CourseWriteRequest;
import com.zlw.eenlightenmentbackend.modules.course.model.entity.Course;
import com.zlw.eenlightenmentbackend.modules.course.model.entity.CourseResource;
import com.zlw.eenlightenmentbackend.modules.course.model.entity.Subject;
import com.zlw.eenlightenmentbackend.modules.course.model.enums.CourseStatus;
import com.zlw.eenlightenmentbackend.modules.course.model.vo.CourseCard;
import com.zlw.eenlightenmentbackend.modules.course.model.vo.CourseDetailResponse;
import com.zlw.eenlightenmentbackend.modules.course.model.vo.CourseVideoResponse;
import com.zlw.eenlightenmentbackend.modules.course.model.vo.ParentCourseResponse;
import com.zlw.eenlightenmentbackend.modules.course.repository.CourseRepository;
import com.zlw.eenlightenmentbackend.modules.course.repository.CourseResourceRepository;
import com.zlw.eenlightenmentbackend.modules.course.repository.LessonRepository;
import com.zlw.eenlightenmentbackend.modules.course.repository.SubjectRepository;

import java.util.List;
import java.util.UUID;
import java.util.ArrayList;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CourseService {
    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final SubjectRepository subjectRepository;
    private final JdbcTemplate jdbcTemplate;
    private final CourseResourceRepository resourceRepository;
    private final VideoLinkParser videoLinkParser;
    private final VideoDurationLookup videoDurationLookup;

    public CourseService(CourseRepository courseRepository, LessonRepository lessonRepository,
                         SubjectRepository subjectRepository, JdbcTemplate jdbcTemplate,
                         CourseResourceRepository resourceRepository, VideoLinkParser videoLinkParser,
                         VideoDurationLookup videoDurationLookup) {
        this.courseRepository = courseRepository;
        this.lessonRepository = lessonRepository;
        this.subjectRepository = subjectRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.resourceRepository = resourceRepository;
        this.videoLinkParser = videoLinkParser;
        this.videoDurationLookup = videoDurationLookup;
    }

    @Transactional(readOnly = true)
    public List<CourseCard> listPublishedCourses() {
        return courseRepository.findByStatusOrderBySortOrderAscCreatedAtDesc(CourseStatus.PUBLISHED)
                .stream()
                .map(this::toCourseCard)
                .toList();
    }

    @Transactional(readOnly = true)
    public CourseDetailResponse getPublishedCourse(UUID id) {
        Course course = courseRepository.findByIdAndStatus(id, CourseStatus.PUBLISHED)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "课程不存在"));
        List<CourseVideoResponse> videos = videosFor(id);
        return CourseDetailResponse.from(course, videos.size(), durationMinutes(videos), videos);
    }

    @Transactional(readOnly = true)
    public List<ParentCourseResponse> listForParent() {
        return courseRepository.findAll().stream()
                .sorted(java.util.Comparator.comparingInt(Course::getSortOrder)
                        .thenComparing(Course::getCreatedAt, java.util.Comparator.reverseOrder()))
                .map(course -> ParentCourseResponse.from(course,
                        lessonRepository.countForCourseAndStatus(course.getId(), CourseStatus.PUBLISHED),
                        lessonRepository.totalMinutesForCourseAndStatus(course.getId(), CourseStatus.PUBLISHED),
                        videosFor(course.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SubjectResponse> listSubjects() {
        return subjectRepository.findByIsActiveTrueOrderBySortOrderAsc().stream()
                .map(subject -> new SubjectResponse(subject.getCode(), subject.getName()))
                .toList();
    }

    @Transactional
    public ParentCourseResponse create(CourseWriteRequest request) {
        Subject subject = findSubject(request.subjectCode());
        Course course = courseRepository.save(new Course(subject, request.title().trim(), request.stage().trim(),
                request.description(), request.icon(), request.theme(), request.sortOrder()));
        saveVideos(course, request.videoLinks());
        return ParentCourseResponse.from(course, 0, 0, videosFor(course.getId()));
    }

    @Transactional
    public ParentCourseResponse update(UUID id, CourseWriteRequest request) {
        Course course = findCourse(id);
        course.update(findSubject(request.subjectCode()), request.title().trim(), request.stage().trim(),
                request.description(), request.icon(), request.theme(), request.sortOrder());
        saveVideos(course, request.videoLinks());
        Course saved = courseRepository.save(course);
        if (saved.getStatus() == CourseStatus.PUBLISHED) incrementContentVersion();
        return ParentCourseResponse.from(saved,
                lessonRepository.countForCourseAndStatus(id, CourseStatus.PUBLISHED),
                lessonRepository.totalMinutesForCourseAndStatus(id, CourseStatus.PUBLISHED), videosFor(id));
    }

    @Transactional
    public ParentCourseResponse publish(UUID id) {
        Course course = findCourse(id);
        if (resourceRepository.countByCourseId(id) == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请先添加至少一个视频链接，再发布课程");
        }
        course.publish();
        incrementContentVersion();
        return ParentCourseResponse.from(course,
                lessonRepository.countForCourseAndStatus(id, CourseStatus.PUBLISHED),
                lessonRepository.totalMinutesForCourseAndStatus(id, CourseStatus.PUBLISHED), videosFor(id));
    }

    @Transactional
    public void archive(UUID id) {
        Course course = findCourse(id);
        boolean wasPublished = course.getStatus() == CourseStatus.PUBLISHED;
        course.archive();
        if (wasPublished) incrementContentVersion();
    }

    private Course findCourse(UUID id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "课程不存在"));
    }

    private Subject findSubject(String code) {
        return subjectRepository.findByCodeAndIsActiveTrue(code.trim().toUpperCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "请选择有效学科"));
    }

    private void incrementContentVersion() {
        jdbcTemplate.update("UPDATE content_versions SET version = version + 1, updated_at = CURRENT_TIMESTAMP WHERE id = 1");
    }

    private void saveVideos(Course course, List<String> links) {
        List<String> cleanLinks = links == null ? List.of() : links.stream()
                .map(String::trim).filter(link -> !link.isEmpty()).toList();
        if (cleanLinks.size() > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "每门课程最多添加 10 个视频链接");
        }
        List<VideoLinkParser.ParsedVideoLink> parsed = new ArrayList<>();
        for (int index = 0; index < cleanLinks.size(); index++) {
            parsed.add(videoLinkParser.parse(cleanLinks.get(index), "课程视频 " + (index + 1), index));
        }
        resourceRepository.deleteByCourseId(course.getId());
        resourceRepository.flush();
        for (VideoLinkParser.ParsedVideoLink video : parsed) {
            resourceRepository.save(new CourseResource(course, video.title(), video.provider(),
                    video.sourceUrl(), video.embedUrl(), video.sortOrder(), videoDurationLookup.findSeconds(video)));
        }
    }

    private List<CourseVideoResponse> videosFor(UUID courseId) {
        return resourceRepository.findByCourseIdOrderBySortOrderAsc(courseId).stream()
                .map(resource -> {
                    Integer durationSeconds = resource.getDurationSeconds();
                    if (durationSeconds == null) {
                        durationSeconds = videoDurationLookup.findSeconds(new VideoLinkParser.ParsedVideoLink(
                                resource.getTitle(), resource.getProvider(), resource.getSourceUrl(),
                                resource.getEmbedUrl(), resource.getSortOrder()));
                    }
                    return new CourseVideoResponse(resource.getId(), resource.getTitle(),
                            resource.getProvider().name(), resource.getSourceUrl(), resource.getEmbedUrl(),
                            resource.getSortOrder(), durationSeconds);
                }).toList();
    }

    private CourseCard toCourseCard(Course course) {
        List<CourseVideoResponse> videos = videosFor(course.getId());
        return new CourseCard(course.getId(), course.getTitle(), course.getSubject().getName(), course.getStage(),
                course.getDescription(), videos.size(), durationMinutes(videos), course.getIcon(), course.getTheme());
    }

    private Long durationMinutes(List<CourseVideoResponse> videos) {
        if (videos.isEmpty() || videos.stream().anyMatch(video -> video.durationSeconds() == null)) return null;
        long seconds = videos.stream().mapToLong(CourseVideoResponse::durationSeconds).sum();
        return (seconds + 59) / 60;
    }

    public record SubjectResponse(String code, String name) {}
}
