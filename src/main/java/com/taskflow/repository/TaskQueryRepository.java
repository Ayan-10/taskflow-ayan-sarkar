package com.taskflow.repository;

import com.taskflow.entity.TaskEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Tuple;
import jakarta.persistence.TypedQuery;
import com.taskflow.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class TaskQueryRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public Page<TaskEntity> findByProjectIdAndFilters(
            UUID projectId,
            TaskStatus status,
            UUID assigneeId,
            Pageable pageable
    ) {
        StringBuilder contentQuery = new StringBuilder("""
                select t
                from TaskEntity t
                join fetch t.project p
                join fetch p.owner
                left join fetch t.assignee
                join fetch t.createdBy
                where p.id = :projectId
                """);

        StringBuilder countQuery = new StringBuilder("""
                select count(t.id)
                from TaskEntity t
                join t.project p
                where p.id = :projectId
                """);

        if (status != null) {
            contentQuery.append(" and t.status = :status");
            countQuery.append(" and t.status = :status");
        }

        if (assigneeId != null) {
            contentQuery.append(" and t.assignee.id = :assigneeId");
            countQuery.append(" and t.assignee.id = :assigneeId");
        }

        contentQuery.append(" order by t.createdAt desc");

        TypedQuery<TaskEntity> typedContentQuery = entityManager.createQuery(contentQuery.toString(), TaskEntity.class)
                .setParameter("projectId", projectId)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize());

        TypedQuery<Long> typedCountQuery = entityManager.createQuery(countQuery.toString(), Long.class)
                .setParameter("projectId", projectId);

        if (status != null) {
            typedContentQuery.setParameter("status", status);
            typedCountQuery.setParameter("status", status);
        }

        if (assigneeId != null) {
            typedContentQuery.setParameter("assigneeId", assigneeId);
            typedCountQuery.setParameter("assigneeId", assigneeId);
        }

        return new PageImpl<>(typedContentQuery.getResultList(), pageable, typedCountQuery.getSingleResult());
    }

    public List<TaskEntity> findByProjectId(UUID projectId) {
        return entityManager.createQuery("""
                        select t
                        from TaskEntity t
                        join fetch t.project p
                        join fetch p.owner
                        left join fetch t.assignee
                        join fetch t.createdBy
                        where p.id = :projectId
                        order by t.createdAt desc
                        """, TaskEntity.class)
                .setParameter("projectId", projectId)
                .getResultList();
    }

    public Optional<TaskEntity> findDetailedById(UUID taskId) {
        List<TaskEntity> tasks = entityManager.createQuery("""
                        select t
                        from TaskEntity t
                        join fetch t.project p
                        join fetch p.owner
                        left join fetch t.assignee
                        join fetch t.createdBy
                        where t.id = :taskId
                        """, TaskEntity.class)
                .setParameter("taskId", taskId)
                .getResultList();

        return tasks.stream().findFirst();
    }

    public List<StatusCount> countByStatus(UUID projectId) {
        List<Tuple> rows = entityManager.createQuery("""
                        select t.status as status, count(t.id) as taskCount
                        from TaskEntity t
                        where t.project.id = :projectId
                        group by t.status
                        order by t.status
                        """, Tuple.class)
                .setParameter("projectId", projectId)
                .getResultList();

        List<StatusCount> counts = new ArrayList<>();
        for (Tuple row : rows) {
            counts.add(new StatusCount(row.get("status", TaskStatus.class).name(), row.get("taskCount", Long.class)));
        }
        return counts;
    }

    public List<AssigneeCount> countByAssignee(UUID projectId) {
        List<Tuple> rows = entityManager.createQuery("""
                        select t.assignee.id as assigneeId,
                               t.assignee.name as assigneeName,
                               t.assignee.email as assigneeEmail,
                               count(t.id) as taskCount
                        from TaskEntity t
                        where t.project.id = :projectId
                          and t.assignee is not null
                        group by t.assignee.id, t.assignee.name, t.assignee.email
                        order by count(t.id) desc, t.assignee.name asc
                        """, Tuple.class)
                .setParameter("projectId", projectId)
                .getResultList();

        List<AssigneeCount> counts = new ArrayList<>();
        for (Tuple row : rows) {
            counts.add(new AssigneeCount(
                    row.get("assigneeId", UUID.class),
                    row.get("assigneeName", String.class),
                    row.get("assigneeEmail", String.class),
                    row.get("taskCount", Long.class)
            ));
        }
        return counts;
    }

    public record StatusCount(String status, long taskCount) {
    }

    public record AssigneeCount(UUID assigneeId, String assigneeName, String assigneeEmail, long taskCount) {
    }
}
