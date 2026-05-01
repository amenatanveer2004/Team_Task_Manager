package org.teamtaskmanager.service;

import org.teamtaskmanager.domain.AppUser;
import org.teamtaskmanager.domain.Project;
import org.teamtaskmanager.domain.ProjectMember;
import org.teamtaskmanager.domain.ProjectStatus;
import org.teamtaskmanager.domain.Role;
import org.teamtaskmanager.repository.ProjectMemberRepository;
import org.teamtaskmanager.repository.ProjectRepository;
import org.teamtaskmanager.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;

    public ProjectService(
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            UserRepository userRepository
    ) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Project createProject(AppUser actor, String name, String description) {
        requireAdmin(actor);
        var project = new Project();
        project.setName(name);
        project.setDescription(description);
        project.setCreatedBy(actor);
        return projectRepository.save(project);
    }

    @Transactional
    public Project updateProject(AppUser actor, Long projectId, String name, String description, ProjectStatus status) {
        requireAdmin(actor);
        var project = requireProject(projectId);
        if (!project.getCreatedBy().getId().equals(actor.getId())) {
            throw new AccessDeniedException("Only the project admin can update the project");
        }
        if (name != null && !name.isBlank()) {
            project.setName(name);
        }
        project.setDescription(description);
        if (status != null) {
            project.setStatus(status);
        }
        return projectRepository.save(project);
    }

    @Transactional(readOnly = true)
    public Project requireProject(Long projectId) {
        return projectRepository.findByIdWithCreatedBy(projectId)
                .orElseThrow(() -> new NotFoundException("Project not found"));
    }

    @Transactional(readOnly = true)
    public boolean isMember(Long projectId, Long userId) {
        return projectMemberRepository.existsByProjectIdAndUserId(projectId, userId);
    }

    @Transactional
    public void addMember(AppUser actor, Long projectId, String memberEmail) {
        requireAdmin(actor);
        var project = requireProject(projectId);

        if (!project.getCreatedBy().getId().equals(actor.getId())) {
            throw new AccessDeniedException("Only the project admin can add members");
        }

        var user = userRepository.findByEmailIgnoreCase(memberEmail)
                .orElseThrow(() -> new NotFoundException("User not found for email"));

        if (projectMemberRepository.existsByProjectIdAndUserId(projectId, user.getId())) {
            return;
        }

        var pm = new ProjectMember();
        pm.setProject(project);
        pm.setUser(user);
        projectMemberRepository.save(pm);
    }

    @Transactional
    public void addMemberByUserId(AppUser actor, Long projectId, Long memberUserId) {
        requireAdmin(actor);
        var project = requireProject(projectId);

        if (!project.getCreatedBy().getId().equals(actor.getId())) {
            throw new AccessDeniedException("Only the project admin can add members");
        }

        var user = userRepository.findById(memberUserId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (projectMemberRepository.existsByProjectIdAndUserId(projectId, user.getId())) {
            return;
        }

        var pm = new ProjectMember();
        pm.setProject(project);
        pm.setUser(user);
        projectMemberRepository.save(pm);
    }

    @Transactional(readOnly = true)
    public List<Project> listProjectsFor(AppUser actor) {
        if (actor.getRole() == Role.ADMIN) {
            return projectRepository.findByCreatedByIdOrderByUpdatedAtDesc(actor.getId());
        }
        return projectRepository.findMemberProjects(actor.getId());
    }

    private static void requireAdmin(AppUser actor) {
        if (actor.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Admin access required");
        }
    }
}
