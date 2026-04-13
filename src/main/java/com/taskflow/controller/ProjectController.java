package com.taskflow.controller;

import com.taskflow.dto.request.project.CreateProjectRequest;
import com.taskflow.dto.request.project.UpdateProjectRequest;
import com.taskflow.dto.request.task.CreateTaskRequest;
import com.taskflow.dto.response.common.PagedResponse;
import com.taskflow.dto.response.project.ProjectDetailResponse;
import com.taskflow.dto.response.project.ProjectResponse;
import com.taskflow.dto.response.project.ProjectStatsResponse;
import com.taskflow.dto.response.task.TaskResponse;
import com.taskflow.enums.TaskStatus;
import com.taskflow.security.AuthenticatedUser;
import com.taskflow.service.ProjectService;
import com.taskflow.service.TaskService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Validated
@RestController
@RequestMapping("/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final TaskService taskService;

    public ProjectController(ProjectService projectService, TaskService taskService) {
        this.projectService = projectService;
        this.taskService = taskService;
    }

    @GetMapping
    public PagedResponse<ProjectResponse> listProjects(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @RequestParam(defaultValue = "1") @Min(value = 1, message = "must be at least 1") int page,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "must be at least 1") @Max(value = 100, message = "must be at most 100") int limit
    ) {
        return projectService.listProjects(currentUser, page, limit);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse createProject(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @Valid @RequestBody CreateProjectRequest request
    ) {
        return projectService.createProject(request, currentUser);
    }

    @GetMapping("/{projectId}")
    public ProjectDetailResponse getProject(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        return projectService.getProject(projectId, currentUser);
    }

    @PatchMapping("/{projectId}")
    public ProjectResponse updateProject(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @Valid @RequestBody UpdateProjectRequest request
    ) {
        return projectService.updateProject(projectId, request, currentUser);
    }

    @DeleteMapping("/{projectId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProject(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        projectService.deleteProject(projectId, currentUser);
    }

    @GetMapping("/{projectId}/tasks")
    public PagedResponse<TaskResponse> listTasks(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false, name = "assignee") UUID assigneeId,
            @RequestParam(defaultValue = "1") @Min(value = 1, message = "must be at least 1") int page,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "must be at least 1") @Max(value = 100, message = "must be at most 100") int limit
    ) {
        return taskService.listTasks(projectId, status, assigneeId, page, limit, currentUser);
    }

    @PostMapping("/{projectId}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse createTask(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @Valid @RequestBody CreateTaskRequest request
    ) {
        return taskService.createTask(projectId, request, currentUser);
    }

    @GetMapping("/{projectId}/stats")
    public ProjectStatsResponse getProjectStats(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        return projectService.getProjectStats(projectId, currentUser);
    }
}
