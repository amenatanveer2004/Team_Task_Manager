package org.teamtaskmanager.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.teamtaskmanager.domain.ProjectStatus;
import org.teamtaskmanager.repository.ProjectRepository;

@Configuration
public class ProjectStatusBackfill {
    @Bean
    public ApplicationRunner projectStatusBackfillRunner(ProjectRepository projectRepository) {
        return args -> projectRepository.backfillNullStatus(ProjectStatus.ACTIVE);
    }
}

