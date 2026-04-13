package com.taskflow.mapper;

import com.taskflow.dto.response.auth.UserResponse;
import com.taskflow.dto.response.project.UserSummaryResponse;
import com.taskflow.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toUserResponse(UserEntity user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getCreatedAt());
    }

    public UserSummaryResponse toUserSummary(UserEntity user) {
        if (user == null) {
            return null;
        }

        return new UserSummaryResponse(user.getId(), user.getName(), user.getEmail());
    }
}
