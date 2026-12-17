package com.zlw.eenlightenmentbackend.modules.course.model.vo;

import java.util.UUID;

public record CourseCard(
        UUID id,
        String title,
        String subject,
        String stage,
        String description,
        long lessonCount,
        Long durationMinutes,
        String icon,
        String theme
) {
}
