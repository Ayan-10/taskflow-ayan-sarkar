package com.taskflow.dto.response.project;

import com.taskflow.dto.response.task.TaskResponse;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ProjectDetailResponse(
        UUID id,
        String name,
        String description,
        UserSummaryResponse owner,
        Instant createdAt,
        List<TaskResponse> tasks
) {
}
