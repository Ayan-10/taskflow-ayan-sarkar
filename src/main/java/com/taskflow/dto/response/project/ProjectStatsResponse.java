package com.taskflow.dto.response.project;

import java.util.List;
import java.util.Map;

public record ProjectStatsResponse(
        Map<String, Long> countsByStatus,
        List<AssigneeTaskCountResponse> countsByAssignee
) {
}
