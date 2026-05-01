package org.teamtaskmanager.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.teamtaskmanager.domain.ProjectStatus;

public final class ProjectDtos {
    private ProjectDtos() {
    }

    public record CreateProjectRequest(@NotBlank String name, String description) {
    }

    public record UpdateProjectRequest(@NotBlank String name, String description, ProjectStatus status) {
    }

    public record AddMemberRequest(@Email @NotBlank String email) {
    }

    public record ProjectResponse(Long id, String name, String description, ProjectStatus status) {
    }
}
