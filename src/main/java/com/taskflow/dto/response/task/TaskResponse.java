package com.taskflow.dto.response.task;

import com.taskflow.dto.response.project.UserSummaryResponse;
import com.taskflow.enums.TaskPriority;
import com.taskflow.enums.TaskStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record TaskResponse(
        UUID id,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        UUID projectId,
        UserSummaryResponse assignee,
        UserSummaryResponse createdBy,
        LocalDate dueDate,
        Instant createdAt,
        Instant updatedAt
) {
}
