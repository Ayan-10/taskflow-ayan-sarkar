package com.taskflow.repository;

import com.taskflow.entity.ProjectEntity;
import com.taskflow.entity.TaskEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ProjectQueryRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public Page<ProjectEntity> findVisibleProjects(UUID userId, Pageable pageable) {
        List<ProjectEntity> projects = entityManager.createQuery("""
                        select distinct p
                        from ProjectEntity p
                        join fetch p.owner
                        left join TaskEntity t on t.project = p
                        where p.owner.id = :userId
                           or t.assignee.id = :userId
                           or t.createdBy.id = :userId
                        order by p.createdAt desc
                        """, ProjectEntity.class)
                .setParameter("userId", userId)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList();

        Long total = entityManager.createQuery("""
                        select count(distinct p.id)
                        from ProjectEntity p
                        left join TaskEntity t on t.project = p
                        where p.owner.id = :userId
                           or t.assignee.id = :userId
                           or t.createdBy.id = :userId
                        """, Long.class)
                .setParameter("userId", userId)
                .getSingleResult();

        return new PageImpl<>(projects, pageable, total);
    }

    public Optional<ProjectEntity> findDetailedById(UUID projectId) {
        List<ProjectEntity> projects = entityManager.createQuery("""
                        select p
                        from ProjectEntity p
                        join fetch p.owner
                        where p.id = :projectId
                        """, ProjectEntity.class)
                .setParameter("projectId", projectId)
                .getResultList();

        return projects.stream().findFirst();
    }
}
