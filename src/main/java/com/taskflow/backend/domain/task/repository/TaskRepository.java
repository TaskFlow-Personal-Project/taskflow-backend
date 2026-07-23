package com.taskflow.backend.domain.task.repository;

import com.taskflow.backend.domain.task.entity.Task;
import com.taskflow.backend.domain.task.entity.TaskStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    Page<Task> findAllByProjectIdAndStatusAndAssigneeIdAndTitleContaining(
            Long projectId,
            TaskStatus status,
            Long assigneeId,
            String keyword,
            Pageable pageable
    );

    Page<Task> findAllByProjectIdAndStatusAndTitleContaining(
            Long projectId,
            TaskStatus status,
            String keyword,
            Pageable pageable
    );

    Page<Task> findAllByProjectIdAndAssigneeIdAndTitleContaining(
            Long projectId,
            Long assigneeId,
            String keyword,
            Pageable pageable
    );

    Page<Task> findAllByProjectIdAndTitleContaining(
            Long projectId,
            String keyword,
            Pageable pageable
    );

    Optional<Task> findByIdAndProjectId(
            Long taskId,
            Long projectId
    );

    @Lock(LockModeType.OPTIMISTIC)
    @Query("""
            SELECT t
            FROM Task t
            WHERE t.id = :taskId
            AND t.project.id = :projectId
            """)
    Optional<Task> findTaskWithOptimisticLock(
            @Param("taskId") Long taskId,
            @Param("projectId") Long projectId
    );
}