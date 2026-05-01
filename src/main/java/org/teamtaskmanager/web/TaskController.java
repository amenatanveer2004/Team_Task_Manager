package org.teamtaskmanager.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.teamtaskmanager.domain.TaskStatus;
import org.teamtaskmanager.repository.UserRepository;
import org.teamtaskmanager.service.TaskService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
public class TaskController extends ViewControllerBase {
    private final TaskService taskService;

    public TaskController(UserRepository userRepository, TaskService taskService) {
        super(userRepository);
        this.taskService = taskService;
    }

    public record CreateTaskForm(
            @NotNull Long projectId,
            @NotBlank String title,
            String description,
            @NotNull LocalDate dueDate,
            Long assigneeId
    ) {
    }

    @PostMapping("/tasks")
    public String create(@ModelAttribute CreateTaskForm form) {
        var me = currentUserEntity();
        taskService.createTask(me, form.projectId(), form.title(), form.description(), form.dueDate(), form.assigneeId());
        return "redirect:/projects/" + form.projectId();
    }

    @PostMapping("/tasks/{taskId}/status")
    public String updateStatus(@PathVariable Long taskId, @RequestParam TaskStatus status, @RequestParam Long projectId) {
        var me = currentUserEntity();
        taskService.updateStatus(me, taskId, status);
        return "redirect:/projects/" + projectId;
    }
}

