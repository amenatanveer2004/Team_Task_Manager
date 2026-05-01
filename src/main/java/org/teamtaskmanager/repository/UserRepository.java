package org.teamtaskmanager.repository;

import org.teamtaskmanager.domain.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    @Query("""
            select u
            from AppUser u
            where u.id <> :excludeUserId
            order by lower(u.name) asc, lower(u.email) asc
            """)
    List<AppUser> findAllExcept(@Param("excludeUserId") Long excludeUserId);
}
