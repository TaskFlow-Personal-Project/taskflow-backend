package com.taskflow.backend.domain.task.repository;

import com.taskflow.backend.domain.task.dto.request.TaskSearchCondition;
import com.taskflow.backend.domain.task.entity.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TaskRepositoryCustom {

    Page<Task> searchTasks(
            Long projectId,
            TaskSearchCondition condition,
            Pageable pageable
    );
}