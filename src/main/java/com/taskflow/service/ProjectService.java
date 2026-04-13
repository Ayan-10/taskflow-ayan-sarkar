package com.taskflow.service;

import com.taskflow.common.util.InputNormalizer;
import com.taskflow.dto.request.project.CreateProjectRequest;
import com.taskflow.dto.request.project.UpdateProjectRequest;
import com.taskflow.dto.response.common.PagedResponse;
import com.taskflow.dto.response.project.AssigneeTaskCountResponse;
import com.taskflow.dto.response.project.ProjectDetailResponse;
import com.taskflow.dto.response.project.ProjectResponse;
import com.taskflow.dto.response.project.ProjectStatsResponse;
import com.taskflow.dto.response.project.UserSummaryResponse;
import com.taskflow.dto.response.task.TaskResponse;
import com.taskflow.entity.ProjectEntity;
import com.taskflow.entity.UserEntity;
import com.taskflow.enums.TaskStatus;
import com.taskflow.exception.ApiException;
import com.taskflow.mapper.ProjectMapper;
import com.taskflow.mapper.TaskMapper;
import com.taskflow.repository.ProjectQueryRepository;
import com.taskflow.repository.ProjectRepository;
import com.taskflow.repository.TaskQueryRepository;
import com.taskflow.security.AuthenticatedUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ProjectService {

    private static final Logger log = LoggerFactory.getLogger(ProjectService.class);

    private final ProjectRepository projectRepository;
    private final ProjectQueryRepository projectQueryRepository;
    private final TaskQueryRepository taskQueryRepository;
    private final ProjectLookupService projectLookupService;
    private final UserLookupService userLookupService;
    private final ProjectAuthorizationService projectAuthorizationService;
    private final ProjectMapper projectMapper;
    private final TaskMapper taskMapper;

    public ProjectService(
            ProjectRepository projectRepository,
            ProjectQueryRepository projectQueryRepository,
            TaskQueryRepository taskQueryRepository,
            ProjectLookupService projectLookupService,
            UserLookupService userLookupService,
            ProjectAuthorizationService projectAuthorizationService,
            ProjectMapper projectMapper,
            TaskMapper taskMapper
    ) {
        this.projectRepository = projectRepository;
        this.projectQueryRepository = projectQueryRepository;
        this.taskQueryRepository = taskQueryRepository;
        this.projectLookupService = projectLookupService;
        this.userLookupService = userLookupService;
        this.projectAuthorizationService = projectAuthorizationService;
        this.projectMapper = projectMapper;
        this.taskMapper = taskMapper;
    }

    @Transactional(readOnly = true)
    public PagedResponse<ProjectResponse> listProjects(AuthenticatedUser currentUser, int page, int limit) {
        Page<ProjectResponse> projects = projectQueryRepository.findVisibleProjects(
                        currentUser.id(),
                        PageRequest.of(page - 1, limit)
                )
                .map(projectMapper::toProjectResponse);
        return PagedResponse.from(projects);
    }

    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request, AuthenticatedUser currentUser) {
        UserEntity owner = userLookupService.getRequiredUser(currentUser.id());

        ProjectEntity project = new ProjectEntity();
        project.setName(request.name().trim());
        project.setDescription(InputNormalizer.trimToNull(request.description()));
        project.setOwner(owner);

        ProjectEntity savedProject = projectRepository.save(project);
        log.info(
                "Project created projectId={} ownerId={} name={}",
                savedProject.getId(),
                currentUser.id(),
                savedProject.getName()
        );

        return projectMapper.toProjectResponse(savedProject);
    }

    @Transactional(readOnly = true)
    public ProjectDetailResponse getProject(UUID projectId, AuthenticatedUser currentUser) {
        ProjectEntity project = projectLookupService.getProjectOrThrow(projectId);
        projectAuthorizationService.assertCanView(project, currentUser.id());

        List<TaskResponse> tasks = taskQueryRepository.findByProjectId(projectId).stream()
                .map(taskMapper::toTaskResponse)
                .toList();

        return projectMapper.toProjectDetailResponse(project, tasks);
    }

    @Transactional
    public ProjectResponse updateProject(UUID projectId, UpdateProjectRequest request, AuthenticatedUser currentUser) {
        if (!request.hasAnyField()) {
            throw ApiException.validation("request", "at least one field must be provided");
        }

        ProjectEntity project = projectLookupService.getProjectOrThrow(projectId);
        projectAuthorizationService.assertOwner(project, currentUser.id());

        if (request.isNameSet()) {
            String normalizedName = InputNormalizer.trimToNull(request.getName());
            if (normalizedName == null) {
                throw ApiException.validation("name", "is required");
            }
            project.setName(normalizedName);
        }

        if (request.isDescriptionSet()) {
            project.setDescription(InputNormalizer.trimToNull(request.getDescription()));
        }

        log.info("Project updated projectId={} updatedBy={}", project.getId(), currentUser.id());

        return projectMapper.toProjectResponse(project);
    }

    @Transactional
    public void deleteProject(UUID projectId, AuthenticatedUser currentUser) {
        ProjectEntity project = projectLookupService.getProjectOrThrow(projectId);
        projectAuthorizationService.assertOwner(project, currentUser.id());

        projectRepository.delete(project);
        log.info("Project deleted projectId={} deletedBy={}", project.getId(), currentUser.id());
    }

    @Transactional(readOnly = true)
    public ProjectStatsResponse getProjectStats(UUID projectId, AuthenticatedUser currentUser) {
        ProjectEntity project = projectLookupService.getProjectOrThrow(projectId);
        projectAuthorizationService.assertCanView(project, currentUser.id());

        Map<String, Long> countsByStatus = new LinkedHashMap<>();
        Arrays.stream(TaskStatus.values()).forEach(status -> countsByStatus.put(status.name(), 0L));
        taskQueryRepository.countByStatus(projectId)
                .forEach(row -> countsByStatus.put(row.status(), row.taskCount()));

        List<AssigneeTaskCountResponse> countsByAssignee = taskQueryRepository.countByAssignee(projectId).stream()
                .map(row -> projectMapper.toAssigneeTaskCountResponse(
                        new UserSummaryResponse(row.assigneeId(), row.assigneeName(), row.assigneeEmail()),
                        row.taskCount()
                ))
                .toList();

        return projectMapper.toProjectStatsResponse(countsByStatus, countsByAssignee);
    }
}
