package com.zlw.eenlightenmentbackend.modules.course.model.vo;

import com.zlw.eenlightenmentbackend.modules.course.model.entity.Course;

import java.time.Instant;
import java.util.UUID;
import java.util.List;

public record ParentCourseResponse(
        UUID id,
        String title,
        String subjectCode,
        String subject,
        String stage,
        String description,
        String icon,
        String theme,
        String status,
        int sortOrder,
        long lessonCount,
        long durationMinutes,
        Instant updatedAt,
        List<CourseVideoResponse> videos
) {
    public static ParentCourseResponse from(Course course, long lessonCount, long durationMinutes,
                                     List<CourseVideoResponse> videos) {
        return new ParentCourseResponse(course.getId(), course.getTitle(), course.getSubject().getCode(),
                course.getSubject().getName(), course.getStage(), course.getDescription(), course.getIcon(),
                course.getTheme(), course.getStatus().name(), course.getSortOrder(), lessonCount,
                durationMinutes, course.getUpdatedAt(), videos);
    }
}
