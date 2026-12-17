package com.zlw.eenlightenmentbackend.modules.course.model.vo;

import com.zlw.eenlightenmentbackend.modules.course.model.entity.Course;

import java.util.List;
import java.util.UUID;

public record CourseDetailResponse(
        UUID id,
        String title,
        String subject,
        String stage,
        String description,
        long lessonCount,
        Long durationMinutes,
        String icon,
        String theme,
        List<CourseVideoResponse> videos
) {
    public static CourseDetailResponse from(Course course, long lessonCount, Long durationMinutes,
                                    List<CourseVideoResponse> videos) {
        return new CourseDetailResponse(course.getId(), course.getTitle(), course.getSubject().getName(),
                course.getStage(), course.getDescription(), lessonCount, durationMinutes,
                course.getIcon(), course.getTheme(), videos);
    }
}
