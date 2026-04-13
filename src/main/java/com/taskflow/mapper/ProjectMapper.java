package com.taskflow.mapper;

import com.taskflow.dto.response.project.AssigneeTaskCountResponse;
import com.taskflow.dto.response.project.ProjectDetailResponse;
import com.taskflow.dto.response.project.ProjectResponse;
import com.taskflow.dto.response.project.ProjectStatsResponse;
import com.taskflow.dto.response.project.UserSummaryResponse;
import com.taskflow.dto.response.task.TaskResponse;
import com.taskflow.entity.ProjectEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class ProjectMapper {

    private final UserMapper userMapper;

    public ProjectMapper(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public ProjectResponse toProjectResponse(ProjectEntity project) {
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                userMapper.toUserSummary(project.getOwner()),
                project.getCreatedAt()
        );
    }

    public ProjectDetailResponse toProjectDetailResponse(ProjectEntity project, List<TaskResponse> tasks) {
        return new ProjectDetailResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                userMapper.toUserSummary(project.getOwner()),
                project.getCreatedAt(),
                tasks
        );
    }

    public ProjectStatsResponse toProjectStatsResponse(
            Map<String, Long> countsByStatus,
            List<AssigneeTaskCountResponse> countsByAssignee
    ) {
        return new ProjectStatsResponse(countsByStatus, countsByAssignee);
    }

    public AssigneeTaskCountResponse toAssigneeTaskCountResponse(
            UserSummaryResponse assignee,
            long taskCount
    ) {
        return new AssigneeTaskCountResponse(assignee, taskCount);
    }
}
