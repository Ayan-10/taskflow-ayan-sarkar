package com.taskflow.repository;

import com.taskflow.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TaskRepository extends JpaRepository<TaskEntity, UUID> {

    boolean existsByProject_IdAndAssignee_Id(UUID projectId, UUID assigneeId);

    boolean existsByProject_IdAndCreatedBy_Id(UUID projectId, UUID createdById);
}
