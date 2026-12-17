package com.zlw.eenlightenmentbackend.modules.course.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record CourseWriteRequest(
        @NotBlank @Size(max = 40) String subjectCode,
        @NotBlank @Size(max = 120) String title,
        @NotBlank @Size(max = 60) String stage,
        @Size(max = 1000) String description,
        @NotBlank @Size(max = 32) String icon,
        @NotBlank @Size(max = 24) String theme,
        @PositiveOrZero int sortOrder,
        @NotEmpty @Size(max = 10) List<@NotBlank @Size(max = 2000) String> videoLinks
) {
}
