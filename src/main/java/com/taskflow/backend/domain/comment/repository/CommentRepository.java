package com.taskflow.backend.domain.comment.repository;

import com.taskflow.backend.domain.comment.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findAllByTaskIdOrderByCreatedAtAsc(Long taskId);

    Optional<Comment> findByIdAndTaskId(
            Long commentId,
            Long taskId
    );
}