package com.taskflow.backend.domain.file.repository;

import com.taskflow.backend.domain.file.entity.TaskFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TaskFileRepository extends JpaRepository<TaskFile, Long> {

    List<TaskFile> findAllByTaskIdOrderByCreatedAtDesc(Long taskId);

    Optional<TaskFile> findByIdAndTaskId(
            Long fileId,
            Long taskId
    );
}