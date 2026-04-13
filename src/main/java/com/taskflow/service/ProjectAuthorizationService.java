package com.taskflow.service;

import com.taskflow.entity.ProjectEntity;
import com.taskflow.exception.ApiException;
import com.taskflow.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ProjectAuthorizationService {

    private final TaskRepository taskRepository;

    public ProjectAuthorizationService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public void assertOwner(ProjectEntity project, UUID userId) {
        if (!project.getOwner().getId().equals(userId)) {
            throw ApiException.forbidden();
        }
    }

    public void assertCanView(ProjectEntity project, UUID userId) {
        if (project.getOwner().getId().equals(userId)) {
            return;
        }

        if (taskRepository.existsByProject_IdAndAssignee_Id(project.getId(), userId)) {
            return;
        }

        if (taskRepository.existsByProject_IdAndCreatedBy_Id(project.getId(), userId)) {
            return;
        }

        throw ApiException.forbidden();
    }
}
