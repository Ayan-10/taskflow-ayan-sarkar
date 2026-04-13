package com.taskflow.mapper;

import com.taskflow.dto.response.auth.AuthResponse;
import com.taskflow.entity.UserEntity;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class AuthMapper {

    private final UserMapper userMapper;

    public AuthMapper(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public AuthResponse toAuthResponse(String accessToken, Instant expiresAt, UserEntity user) {
        return new AuthResponse(accessToken, expiresAt, userMapper.toUserResponse(user));
    }
}
