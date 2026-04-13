package com.taskflow.dto.request.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateProjectRequest(
        @NotBlank(message = "is required")
        @Size(max = 160, message = "must be at most 160 characters")
        String name,
        @Size(max = 5000, message = "must be at most 5000 characters")
        String description
) {
}
