package com.taskflow.service;

import com.taskflow.entity.UserEntity;
import com.taskflow.exception.ApiException;
import com.taskflow.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserLookupService {

    private final UserRepository userRepository;

    public UserLookupService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserEntity getRequiredUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(ApiException::unauthenticated);
    }

    public UserEntity getOptionalAssignee(UUID assigneeId) {
        if (assigneeId == null) {
            return null;
        }

        return userRepository.findById(assigneeId)
                .orElseThrow(() -> ApiException.validation("assignee_id", "does not reference an existing user"));
    }
}
