package org.teamtaskmanager.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.teamtaskmanager.domain.TaskStatus;

import java.time.LocalDate;

public final class TaskDtos {
    private TaskDtos() {
    }

    public record CreateTaskRequest(
            @NotBlank String title,
            String description,
            @NotNull LocalDate dueDate,
            Long assigneeId
    ) {
    }

    public record UpdateStatusRequest(@NotNull TaskStatus status) {
    }

    public record UpdateTaskRequest(
            @NotBlank String title,
            String description,
            @NotNull LocalDate dueDate,
            TaskStatus status,
            Long assigneeId
    ) {
    }

    public record TaskResponse(
            Long id,
            Long projectId,
            String title,
            String description,
            TaskStatus status,
            LocalDate dueDate,
            Long assigneeId
    ) {
    }
}
