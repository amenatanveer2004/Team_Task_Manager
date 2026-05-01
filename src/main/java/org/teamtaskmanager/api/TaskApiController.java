package org.teamtaskmanager.api;

import jakarta.validation.Valid;
import org.teamtaskmanager.api.dto.TaskDtos;
import org.teamtaskmanager.repository.UserRepository;
import org.teamtaskmanager.service.TaskService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class TaskApiController extends ApiBase {
    private final TaskService taskService;

    public TaskApiController(UserRepository userRepository, TaskService taskService) {
        super(userRepository);
        this.taskService = taskService;
    }

    @PostMapping("/projects/{projectId}/tasks")
    public TaskDtos.TaskResponse create(@PathVariable Long projectId, @Valid @RequestBody TaskDtos.CreateTaskRequest req) {
        var me = currentUserEntity();
        var t = taskService.createTask(me, projectId, req.title(), req.description(), req.dueDate(), req.assigneeId());
        return new TaskDtos.TaskResponse(
                t.getId(),
                t.getProject().getId(),
                t.getTitle(),
                t.getDescription(),
                t.getStatus(),
                t.getDueDate(),
                t.getAssignee() == null ? null : t.getAssignee().getId()
        );
    }

    @PatchMapping("/tasks/{taskId}/status")
    public TaskDtos.TaskResponse updateStatus(@PathVariable Long taskId, @Valid @RequestBody TaskDtos.UpdateStatusRequest req) {
        var me = currentUserEntity();
        var t = taskService.updateStatus(me, taskId, req.status());
        return new TaskDtos.TaskResponse(
                t.getId(),
                t.getProject().getId(),
                t.getTitle(),
                t.getDescription(),
                t.getStatus(),
                t.getDueDate(),
                t.getAssignee() == null ? null : t.getAssignee().getId()
        );
    }

    @PatchMapping("/tasks/{taskId}")
    public TaskDtos.TaskResponse update(@PathVariable Long taskId, @Valid @RequestBody TaskDtos.UpdateTaskRequest req) {
        var me = currentUserEntity();
        var t = taskService.updateTask(me, taskId, req.title(), req.description(), req.dueDate(), req.status(), req.assigneeId());
        return new TaskDtos.TaskResponse(
                t.getId(),
                t.getProject().getId(),
                t.getTitle(),
                t.getDescription(),
                t.getStatus(),
                t.getDueDate(),
                t.getAssignee() == null ? null : t.getAssignee().getId()
        );
    }
}
