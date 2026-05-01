package org.teamtaskmanager.repository;

import org.teamtaskmanager.domain.ProjectMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {
    boolean existsByProjectIdAndUserId(Long projectId, Long userId);

    Optional<ProjectMember> findByProjectIdAndUserId(Long projectId, Long userId);

    List<ProjectMember> findByProjectIdOrderByCreatedAtAsc(Long projectId);

    @Query("""
            select pm
            from ProjectMember pm
            join fetch pm.user u
            where pm.project.id = :projectId
            order by pm.createdAt asc
            """)
    List<ProjectMember> findByProjectIdWithUserOrderByCreatedAtAsc(@Param("projectId") Long projectId);
}
