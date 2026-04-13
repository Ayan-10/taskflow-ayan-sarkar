package com.taskflow.service;

import com.taskflow.entity.ProjectEntity;
import com.taskflow.exception.ApiException;
import com.taskflow.repository.ProjectQueryRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ProjectLookupService {

    private final ProjectQueryRepository projectQueryRepository;

    public ProjectLookupService(ProjectQueryRepository projectQueryRepository) {
        this.projectQueryRepository = projectQueryRepository;
    }

    public ProjectEntity getProjectOrThrow(UUID projectId) {
        return projectQueryRepository.findDetailedById(projectId)
                .orElseThrow(ApiException::notFound);
    }
}
