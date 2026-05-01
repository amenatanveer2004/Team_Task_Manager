package org.teamtaskmanager.web;

import jakarta.validation.constraints.NotBlank;
import org.teamtaskmanager.domain.AppUser;
import org.teamtaskmanager.domain.ProjectStatus;
import org.teamtaskmanager.repository.ProjectMemberRepository;
import org.teamtaskmanager.repository.UserRepository;
import org.teamtaskmanager.service.ProjectService;
import org.teamtaskmanager.service.TaskService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/projects")
public class ProjectController extends ViewControllerBase {
    private final ProjectService projectService;
    private final TaskService taskService;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;

    public ProjectController(
            UserRepository userRepository,
            ProjectService projectService,
            TaskService taskService,
            ProjectMemberRepository projectMemberRepository
    ) {
        super(userRepository);
        this.userRepository = userRepository;
        this.projectService = projectService;
        this.taskService = taskService;
        this.projectMemberRepository = projectMemberRepository;
    }

    public record CreateProjectForm(@NotBlank String name, String description, java.util.List<Long> memberIds, String memberEmails) {
    }

    public record AddMemberForm(@NotBlank String email) {
    }

    public record UpdateProjectForm(@NotBlank String name, String description, ProjectStatus status) {
    }

    @GetMapping
    public String list(Model model) {
        var me = currentUserEntity();
        model.addAttribute("projects", projectService.listProjectsFor(me));
        model.addAttribute("form", new CreateProjectForm("", "", java.util.List.of(), ""));
        if ("ROLE_ADMIN".equals(currentUserRole())) {
            model.addAttribute("allUsers", userRepository.findAllExcept(me.getId()));
        }
        return "projects/list";
    }

    @PostMapping
    public String create(@ModelAttribute("form") CreateProjectForm form, BindingResult bindingResult, Model model) {
        var me = currentUserEntity();
        if (bindingResult.hasErrors()) {
            model.addAttribute("projects", projectService.listProjectsFor(me));
            model.addAttribute("allUsers", userRepository.findAllExcept(me.getId()));
            return "projects/list";
        }
        var project = projectService.createProject(me, form.name(), form.description());
        if (form.memberIds() != null) {
            for (var userId : form.memberIds()) {
                if (userId != null) {
                    projectService.addMemberByUserId(me, project.getId(), userId);
                }
            }
        }
        for (var email : splitEmails(form.memberEmails())) {
            projectService.addMember(me, project.getId(), email);
        }
        return "redirect:/projects";
    }

    @GetMapping("/{projectId}")
    public String detail(@PathVariable Long projectId, Model model) {
        var me = currentUserEntity();
        var project = projectService.requireProject(projectId);
        var isProjectAdmin = project.getCreatedBy().getId().equals(me.getId());

        var members = projectMemberRepository.findByProjectIdWithUserOrderByCreatedAtAsc(projectId).stream()
                .map(pm -> pm.getUser())
                .toList();
        var assignees = isProjectAdmin
                ? withAdminFirst(project.getCreatedBy(), members)
                : members;

        model.addAttribute("project", project);
        model.addAttribute("isProjectAdmin", isProjectAdmin);
        model.addAttribute("tasks", taskService.listTasksForProject(me, projectId));
        model.addAttribute("addMemberForm", new AddMemberForm(""));
        model.addAttribute("updateProjectForm", new UpdateProjectForm(project.getName(), project.getDescription(), project.getStatus()));
        model.addAttribute("projectStatuses", ProjectStatus.values());
        model.addAttribute("assignees", assignees);
        return "projects/detail";
    }

    @PostMapping("/{projectId}/members")
    public String addMember(@PathVariable Long projectId, @ModelAttribute("addMemberForm") AddMemberForm form) {
        var me = currentUserEntity();
        projectService.addMember(me, projectId, form.email());
        return "redirect:/projects/" + projectId;
    }

    @PostMapping("/{projectId}")
    public String updateProject(@PathVariable Long projectId, @ModelAttribute("updateProjectForm") UpdateProjectForm form) {
        var me = currentUserEntity();
        projectService.updateProject(me, projectId, form.name(), form.description(), form.status());
        return "redirect:/projects/" + projectId;
    }

    private static java.util.List<AppUser> withAdminFirst(AppUser admin, java.util.List<AppUser> members) {
        var out = new java.util.ArrayList<AppUser>(1 + members.size());
        out.add(admin);
        for (var m : members) {
            if (!m.getId().equals(admin.getId())) {
                out.add(m);
            }
        }
        return out;
    }

    private static java.util.List<String> splitEmails(String raw) {
        if (raw == null || raw.isBlank()) {
            return java.util.List.of();
        }
        var parts = raw.split("[,\\n\\r\\t ]+");
        var out = new java.util.ArrayList<String>(parts.length);
        for (var p : parts) {
            var e = p.trim();
            if (!e.isEmpty()) {
                out.add(e);
            }
        }
        return out;
    }
}
