package com.zlw.eenlightenmentbackend.modules.course.model.vo;

import com.zlw.eenlightenmentbackend.modules.course.model.entity.CourseResource;

import java.util.UUID;

public record CourseVideoResponse(
        UUID id,
        String title,
        String provider,
        String sourceUrl,
        String embedUrl,
        int sortOrder,
        Integer durationSeconds
) {
    static CourseVideoResponse from(CourseResource resource) {
        return new CourseVideoResponse(resource.getId(), resource.getTitle(), resource.getProvider().name(),
                resource.getSourceUrl(), resource.getEmbedUrl(), resource.getSortOrder(), resource.getDurationSeconds());
    }
}
