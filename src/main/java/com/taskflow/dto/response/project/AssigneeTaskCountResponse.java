package com.taskflow.dto.response.project;

public record AssigneeTaskCountResponse(
        UserSummaryResponse assignee,
        long taskCount
) {
}
