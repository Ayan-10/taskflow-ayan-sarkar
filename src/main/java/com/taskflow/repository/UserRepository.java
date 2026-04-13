package com.taskflow.repository;

import com.taskflow.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    Optional<UserEntity> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    @Query("select u from UserEntity u where lower(u.email) = lower(:email) and u.id = :id")
    Optional<UserEntity> findByIdAndEmail(@Param("id") UUID id, @Param("email") String email);
}
