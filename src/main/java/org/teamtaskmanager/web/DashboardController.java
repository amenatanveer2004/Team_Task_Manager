package org.teamtaskmanager.web;

import org.teamtaskmanager.domain.TaskStatus;
import org.teamtaskmanager.repository.TaskRepository;
import org.teamtaskmanager.repository.UserRepository;
import org.teamtaskmanager.service.TaskService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController extends ViewControllerBase {
    private final TaskService taskService;
    private final TaskRepository taskRepository;

    public DashboardController(UserRepository userRepository, TaskService taskService, TaskRepository taskRepository) {
        super(userRepository);
        this.taskService = taskService;
        this.taskRepository = taskRepository;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        var me = currentUserEntity();
        model.addAttribute("myTasks", taskService.myTasks(me));
        model.addAttribute("overdue", taskService.myOverdue(me));
        model.addAttribute("countTodo", taskRepository.countByAssigneeIdAndStatus(me.getId(), TaskStatus.TODO));
        model.addAttribute("countInProgress", taskRepository.countByAssigneeIdAndStatus(me.getId(), TaskStatus.IN_PROGRESS));
        model.addAttribute("countDone", taskRepository.countByAssigneeIdAndStatus(me.getId(), TaskStatus.DONE));
        return "dashboard";
    }
}

