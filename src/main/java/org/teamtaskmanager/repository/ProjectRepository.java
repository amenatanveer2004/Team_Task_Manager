package org.teamtaskmanager.repository;

import org.teamtaskmanager.domain.Project;
import org.teamtaskmanager.domain.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByCreatedByIdOrderByUpdatedAtDesc(Long userId);

    @Modifying
    @Transactional
    @Query("update Project p set p.status = :status where p.status is null")
    int backfillNullStatus(@Param("status") ProjectStatus status);

    @Query("""
            select p
            from Project p
            join fetch p.createdBy cb
            where p.id = :projectId
            """)
    Optional<Project> findByIdWithCreatedBy(@Param("projectId") Long projectId);

    @Query("""
            select distinct p
            from Project p
            join ProjectMember pm on pm.project.id = p.id
            where pm.user.id = :userId
            order by p.updatedAt desc
            """)
    List<Project> findMemberProjects(@Param("userId") Long userId);
}
