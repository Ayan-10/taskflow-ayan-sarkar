package com.taskflow.dto.response.project;

import java.time.Instant;
import java.util.UUID;

public record ProjectResponse(
        UUID id,
        String name,
        String description,
        UserSummaryResponse owner,
        Instant createdAt
) {
}
