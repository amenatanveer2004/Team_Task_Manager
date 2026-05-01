package org.teamtaskmanager.service;

import org.teamtaskmanager.domain.AppUser;
import org.teamtaskmanager.domain.Role;
import org.teamtaskmanager.domain.Task;
import org.teamtaskmanager.domain.TaskStatus;
import org.teamtaskmanager.repository.ProjectMemberRepository;
import org.teamtaskmanager.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final ProjectService projectService;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserService userService;

    public TaskService(
            TaskRepository taskRepository,
            ProjectService projectService,
            ProjectMemberRepository projectMemberRepository,
            UserService userService
    ) {
        this.taskRepository = taskRepository;
        this.projectService = projectService;
        this.projectMemberRepository = projectMemberRepository;
        this.userService = userService;
    }

    @Transactional
    public Task createTask(AppUser actor, Long projectId, String title, String description, LocalDate dueDate, Long assigneeId) {
        if (actor.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Only admins can create tasks");
        }
        var project = projectService.requireProject(projectId);
        requireProjectAccess(actor, projectId, project.getCreatedBy().getId());

        var task = new Task();
        task.setProject(project);
        task.setTitle(title);
        task.setDescription(description);
        task.setDueDate(dueDate);

        if (assigneeId != null) {
            var assignee = userService.requireUser(assigneeId);
            if (!project.getCreatedBy().getId().equals(assignee.getId())
                    && !projectMemberRepository.existsByProjectIdAndUserId(projectId, assigneeId)) {
                throw new IllegalArgumentException("Assignee is not in the project");
            }
            task.setAssignee(assignee);
        }

        return taskRepository.save(task);
    }

    @Transactional(readOnly = true)
    public Task requireTask(Long taskId) {
        return taskRepository.findById(taskId).orElseThrow(() -> new NotFoundException("Task not found"));
    }

    @Transactional
    public Task updateStatus(AppUser actor, Long taskId, TaskStatus status) {
        var task = requireTask(taskId);
        var project = task.getProject();
        requireProjectAccess(actor, project.getId(), project.getCreatedBy().getId());

        if (actor.getRole() != Role.ADMIN) {
            if (task.getAssignee() == null || !task.getAssignee().getId().equals(actor.getId())) {
                throw new AccessDeniedException("Only the assignee can update status");
            }
        }

        task.setStatus(status);
        return taskRepository.save(task);
    }

    @Transactional
    public Task updateTask(AppUser actor, Long taskId, String title, String description, LocalDate dueDate, TaskStatus status, Long assigneeId) {
        if (actor.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Only admins can update tasks");
        }

        var task = requireTask(taskId);
        var project = task.getProject();
        requireProjectAccess(actor, project.getId(), project.getCreatedBy().getId());

        task.setTitle(title);
        task.setDescription(description);
        task.setDueDate(dueDate);
        if (status != null) {
            task.setStatus(status);
        }

        if (assigneeId == null) {
            task.setAssignee(null);
        } else {
            var assignee = userService.requireUser(assigneeId);
            if (!project.getCreatedBy().getId().equals(assignee.getId())
                    && !projectMemberRepository.existsByProjectIdAndUserId(project.getId(), assigneeId)) {
                throw new IllegalArgumentException("Assignee is not in the project");
            }
            task.setAssignee(assignee);
        }

        return taskRepository.save(task);
    }

    @Transactional(readOnly = true)
    public List<Task> listTasksForProject(AppUser actor, Long projectId) {
        var project = projectService.requireProject(projectId);
        requireProjectAccess(actor, projectId, project.getCreatedBy().getId());
        return taskRepository.findByProjectIdWithProjectAndAssignee(projectId);
    }

    @Transactional(readOnly = true)
    public List<Task> myTasks(AppUser actor) {
        return taskRepository.findByAssigneeIdOrderByDueDateAsc(actor.getId());
    }

    @Transactional(readOnly = true)
    public List<Task> myOverdue(AppUser actor) {
        return taskRepository.findOverdueAssignedTasks(actor.getId(), TaskStatus.DONE, LocalDate.now());
    }

    private void requireProjectAccess(AppUser actor, Long projectId, Long projectAdminId) {
        if (actor.getRole() == Role.ADMIN) {
            if (!actor.getId().equals(projectAdminId)) {
                throw new AccessDeniedException("Admin can only access own projects");
            }
            return;
        }
        if (!projectMemberRepository.existsByProjectIdAndUserId(projectId, actor.getId())) {
            throw new AccessDeniedException("Not a project member");
        }
    }
}
