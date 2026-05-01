package org.teamtaskmanager.api;

import jakarta.validation.Valid;
import org.teamtaskmanager.api.dto.ProjectDtos;
import org.teamtaskmanager.repository.UserRepository;
import org.teamtaskmanager.service.ProjectService;
import org.teamtaskmanager.service.TaskService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectApiController extends ApiBase {
    private final ProjectService projectService;
    private final TaskService taskService;

    public ProjectApiController(UserRepository userRepository, ProjectService projectService, TaskService taskService) {
        super(userRepository);
        this.projectService = projectService;
        this.taskService = taskService;
    }

    @GetMapping
    public List<ProjectDtos.ProjectResponse> list() {
        var me = currentUserEntity();
        return projectService.listProjectsFor(me).stream()
                .map(p -> new ProjectDtos.ProjectResponse(p.getId(), p.getName(), p.getDescription(), p.getStatus()))
                .toList();
    }

    @PostMapping
    public ProjectDtos.ProjectResponse create(@Valid @RequestBody ProjectDtos.CreateProjectRequest req) {
        var me = currentUserEntity();
        var p = projectService.createProject(me, req.name(), req.description());
        return new ProjectDtos.ProjectResponse(p.getId(), p.getName(), p.getDescription(), p.getStatus());
    }

    @PatchMapping("/{projectId}")
    public ProjectDtos.ProjectResponse update(@PathVariable Long projectId, @Valid @RequestBody ProjectDtos.UpdateProjectRequest req) {
        var me = currentUserEntity();
        var p = projectService.updateProject(me, projectId, req.name(), req.description(), req.status());
        return new ProjectDtos.ProjectResponse(p.getId(), p.getName(), p.getDescription(), p.getStatus());
    }

    @PostMapping("/{projectId}/members")
    public void addMember(@PathVariable Long projectId, @Valid @RequestBody ProjectDtos.AddMemberRequest req) {
        var me = currentUserEntity();
        projectService.addMember(me, projectId, req.email());
    }

    @GetMapping("/{projectId}/tasks")
    public List<org.teamtaskmanager.api.dto.TaskDtos.TaskResponse> tasks(@PathVariable Long projectId) {
        var me = currentUserEntity();
        return taskService.listTasksForProject(me, projectId).stream()
                .map(t -> new org.teamtaskmanager.api.dto.TaskDtos.TaskResponse(
                        t.getId(),
                        t.getProject().getId(),
                        t.getTitle(),
                        t.getDescription(),
                        t.getStatus(),
                        t.getDueDate(),
                        t.getAssignee() == null ? null : t.getAssignee().getId()
                ))
                .toList();
    }
}
