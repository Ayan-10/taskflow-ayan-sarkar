package com.taskflow.dto.response.auth;

import java.time.Instant;

public record AuthResponse(
        String accessToken,
        Instant expiresAt,
        UserResponse user
) {
}
