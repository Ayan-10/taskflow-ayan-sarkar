package com.taskflow.service;

import com.taskflow.entity.TaskEntity;
import com.taskflow.exception.ApiException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class TaskAuthorizationService {

    public void assertCanEdit(TaskEntity task, UUID userId) {
        if (isProjectOwner(task, userId)) {
            return;
        }

        if (task.getCreatedBy().getId().equals(userId)) {
            return;
        }

        if (task.getAssignee() != null && task.getAssignee().getId().equals(userId)) {
            return;
        }

        throw ApiException.forbidden();
    }

    public void assertCanDelete(TaskEntity task, UUID userId) {
        if (isProjectOwner(task, userId) || task.getCreatedBy().getId().equals(userId)) {
            return;
        }

        throw ApiException.forbidden();
    }

    private boolean isProjectOwner(TaskEntity task, UUID userId) {
        return task.getProject().getOwner().getId().equals(userId);
    }
}
