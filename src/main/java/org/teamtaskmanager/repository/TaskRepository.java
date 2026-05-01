package org.teamtaskmanager.repository;

import org.teamtaskmanager.domain.Task;
import org.teamtaskmanager.domain.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByAssigneeIdOrderByDueDateAsc(Long assigneeId);

    List<Task> findByProjectIdOrderByDueDateAsc(Long projectId);

    @Query("""
            select t
            from Task t
            join fetch t.project p
            left join fetch t.assignee a
            where p.id = :projectId
            order by t.dueDate asc
            """)
    List<Task> findByProjectIdWithProjectAndAssignee(@Param("projectId") Long projectId);

    long countByAssigneeIdAndStatus(Long assigneeId, TaskStatus status);

    @Query("""
            select t
            from Task t
            where t.assignee.id = :assigneeId
              and t.status <> :done
              and t.dueDate < :today
            order by t.dueDate asc
            """)
    List<Task> findOverdueAssignedTasks(
            @Param("assigneeId") Long assigneeId,
            @Param("done") TaskStatus done,
            @Param("today") LocalDate today
    );
}
