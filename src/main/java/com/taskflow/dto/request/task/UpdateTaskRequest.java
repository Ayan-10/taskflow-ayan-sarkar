package com.taskflow.dto.request.task;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.taskflow.enums.TaskPriority;
import com.taskflow.enums.TaskStatus;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public class UpdateTaskRequest {

    @Pattern(regexp = ".*\\S.*", message = "must not be blank")
    @Size(max = 200, message = "must be at most 200 characters")
    private String title;

    @Size(max = 5000, message = "must be at most 5000 characters")
    private String description;

    private TaskStatus status;
    private TaskPriority priority;
    private UUID assigneeId;
    private LocalDate dueDate;

    private boolean titleSet;
    private boolean descriptionSet;
    private boolean statusSet;
    private boolean prioritySet;
    private boolean assigneeIdSet;
    private boolean dueDateSet;

    public String getTitle() {
        return title;
    }

    @JsonSetter("title")
    public void setTitle(String title) {
        this.title = title;
        this.titleSet = true;
    }

    public String getDescription() {
        return description;
    }

    @JsonSetter("description")
    public void setDescription(String description) {
        this.description = description;
        this.descriptionSet = true;
    }

    public TaskStatus getStatus() {
        return status;
    }

    @JsonSetter("status")
    public void setStatus(TaskStatus status) {
        this.status = status;
        this.statusSet = true;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    @JsonSetter("priority")
    public void setPriority(TaskPriority priority) {
        this.priority = priority;
        this.prioritySet = true;
    }

    public UUID getAssigneeId() {
        return assigneeId;
    }

    @JsonSetter("assignee_id")
    public void setAssigneeId(UUID assigneeId) {
        this.assigneeId = assigneeId;
        this.assigneeIdSet = true;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    @JsonSetter("due_date")
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
        this.dueDateSet = true;
    }

    public boolean hasAnyField() {
        return titleSet || descriptionSet || statusSet || prioritySet || assigneeIdSet || dueDateSet;
    }

    public boolean isTitleSet() {
        return titleSet;
    }

    public boolean isDescriptionSet() {
        return descriptionSet;
    }

    public boolean isStatusSet() {
        return statusSet;
    }

    public boolean isPrioritySet() {
        return prioritySet;
    }

    public boolean isAssigneeIdSet() {
        return assigneeIdSet;
    }

    public boolean isDueDateSet() {
        return dueDateSet;
    }
}
