package com.taskflow.service;

import com.taskflow.common.util.InputNormalizer;
import com.taskflow.dto.request.task.CreateTaskRequest;
import com.taskflow.dto.request.task.UpdateTaskRequest;
import com.taskflow.dto.response.common.PagedResponse;
import com.taskflow.dto.response.task.TaskResponse;
import com.taskflow.entity.ProjectEntity;
import com.taskflow.entity.TaskEntity;
import com.taskflow.enums.TaskPriority;
import com.taskflow.enums.TaskStatus;
import com.taskflow.exception.ApiException;
import com.taskflow.mapper.TaskMapper;
import com.taskflow.repository.TaskQueryRepository;
import com.taskflow.repository.TaskRepository;
import com.taskflow.security.AuthenticatedUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class TaskService {

    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    private final TaskRepository taskRepository;
    private final TaskQueryRepository taskQueryRepository;
    private final ProjectLookupService projectLookupService;
    private final UserLookupService userLookupService;
    private final ProjectAuthorizationService projectAuthorizationService;
    private final TaskAuthorizationService taskAuthorizationService;
    private final TaskMapper taskMapper;

    public TaskService(
            TaskRepository taskRepository,
            TaskQueryRepository taskQueryRepository,
            ProjectLookupService projectLookupService,
            UserLookupService userLookupService,
            ProjectAuthorizationService projectAuthorizationService,
            TaskAuthorizationService taskAuthorizationService,
            TaskMapper taskMapper
    ) {
        this.taskRepository = taskRepository;
        this.taskQueryRepository = taskQueryRepository;
        this.projectLookupService = projectLookupService;
        this.userLookupService = userLookupService;
        this.projectAuthorizationService = projectAuthorizationService;
        this.taskAuthorizationService = taskAuthorizationService;
        this.taskMapper = taskMapper;
    }

    @Transactional(readOnly = true)
    public PagedResponse<TaskResponse> listTasks(
            UUID projectId,
            TaskStatus status,
            UUID assigneeId,
            int page,
            int limit,
            AuthenticatedUser currentUser
    ) {
        ProjectEntity project = projectLookupService.getProjectOrThrow(projectId);
        projectAuthorizationService.assertCanView(project, currentUser.id());

        Page<TaskResponse> tasks = taskQueryRepository.findByProjectIdAndFilters(
                        projectId,
                        status,
                        assigneeId,
                        PageRequest.of(page - 1, limit, Sort.by(Sort.Direction.DESC, "createdAt"))
                )
                .map(taskMapper::toTaskResponse);

        return PagedResponse.from(tasks);
    }

    @Transactional
    public TaskResponse createTask(UUID projectId, CreateTaskRequest request, AuthenticatedUser currentUser) {
        ProjectEntity project = projectLookupService.getProjectOrThrow(projectId);
        projectAuthorizationService.assertCanView(project, currentUser.id());

        TaskEntity task = new TaskEntity();
        task.setTitle(request.title().trim());
        task.setDescription(InputNormalizer.trimToNull(request.description()));
        task.setStatus(request.status() != null ? request.status() : TaskStatus.todo);
        task.setPriority(request.priority() != null ? request.priority() : TaskPriority.medium);
        task.setProject(project);
        task.setCreatedBy(userLookupService.getRequiredUser(currentUser.id()));
        task.setAssignee(userLookupService.getOptionalAssignee(request.assigneeId()));
        task.setDueDate(request.dueDate());

        TaskEntity savedTask = taskRepository.save(task);
        log.info("Task created taskId={} projectId={} createdBy={}", savedTask.getId(), projectId, currentUser.id());

        return taskMapper.toTaskResponse(savedTask);
    }

    @Transactional
    public TaskResponse updateTask(UUID taskId, UpdateTaskRequest request, AuthenticatedUser currentUser) {
        if (!request.hasAnyField()) {
            throw ApiException.validation("request", "at least one field must be provided");
        }

        TaskEntity task = getTaskOrThrow(taskId);
        taskAuthorizationService.assertCanEdit(task, currentUser.id());

        if (request.isTitleSet()) {
            String normalizedTitle = InputNormalizer.trimToNull(request.getTitle());
            if (normalizedTitle == null) {
                throw ApiException.validation("title", "is required");
            }
            task.setTitle(normalizedTitle);
        }

        if (request.isDescriptionSet()) {
            task.setDescription(InputNormalizer.trimToNull(request.getDescription()));
        }

        if (request.isStatusSet()) {
            if (request.getStatus() == null) {
                throw ApiException.validation("status", "is required");
            }
            task.setStatus(request.getStatus());
        }

        if (request.isPrioritySet()) {
            if (request.getPriority() == null) {
                throw ApiException.validation("priority", "is required");
            }
            task.setPriority(request.getPriority());
        }

        if (request.isAssigneeIdSet()) {
            task.setAssignee(userLookupService.getOptionalAssignee(request.getAssigneeId()));
        }

        if (request.isDueDateSet()) {
            task.setDueDate(request.getDueDate());
        }

        log.info("Task updated taskId={} updatedBy={}", task.getId(), currentUser.id());

        return taskMapper.toTaskResponse(task);
    }

    @Transactional
    public void deleteTask(UUID taskId, AuthenticatedUser currentUser) {
        TaskEntity task = getTaskOrThrow(taskId);
        taskAuthorizationService.assertCanDelete(task, currentUser.id());

        taskRepository.delete(task);
        log.info("Task deleted taskId={} deletedBy={}", task.getId(), currentUser.id());
    }

    private TaskEntity getTaskOrThrow(UUID taskId) {
        return taskQueryRepository.findDetailedById(taskId)
                .orElseThrow(ApiException::notFound);
    }
}
