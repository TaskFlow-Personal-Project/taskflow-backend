package com.taskflow.backend.domain.task.repository;

import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.taskflow.backend.domain.task.dto.request.TaskSearchCondition;
import com.taskflow.backend.domain.task.entity.QTask;
import com.taskflow.backend.domain.task.entity.Task;
import com.taskflow.backend.domain.task.entity.TaskStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

@RequiredArgsConstructor
public class TaskRepositoryImpl implements TaskRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    private final QTask task = QTask.task;

    @Override
    public Page<Task> searchTasks(
            Long projectId,
            TaskSearchCondition condition,
            Pageable pageable
    ) {
        List<Task> content = queryFactory
                .selectFrom(task)
                .leftJoin(task.assignee).fetchJoin()
                .leftJoin(task.creator).fetchJoin()
                .where(
                        projectIdEq(projectId),
                        statusEq(condition.status()),
                        assigneeIdEq(condition.assigneeId()),
                        keywordContains(condition.keyword())
                )
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .orderBy(
                        dueDateAsc(),
                        createdAtDesc()
                )
                .fetch();

        Long total = queryFactory
                .select(task.count())
                .from(task)
                .where(
                        projectIdEq(projectId),
                        statusEq(condition.status()),
                        assigneeIdEq(condition.assigneeId()),
                        keywordContains(condition.keyword())
                )
                .fetchOne();

        return new PageImpl<>(
                content,
                pageable,
                total == null ? 0 : total
        );
    }

    private BooleanExpression projectIdEq(Long projectId) {
        return task.project.id.eq(projectId);
    }

    private BooleanExpression statusEq(TaskStatus status) {
        if (status == null) {
            return null;
        }

        return task.status.eq(status);
    }

    private BooleanExpression assigneeIdEq(Long assigneeId) {
        if (assigneeId == null) {
            return null;
        }

        return task.assignee.id.eq(assigneeId);
    }

    private BooleanExpression keywordContains(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }

        return task.title.containsIgnoreCase(keyword)
                .or(task.description.containsIgnoreCase(keyword));
    }

    private OrderSpecifier<?> dueDateAsc() {
        return task.dueDate.asc().nullsLast();
    }

    private OrderSpecifier<?> createdAtDesc() {
        return task.createdAt.desc();
    }
}