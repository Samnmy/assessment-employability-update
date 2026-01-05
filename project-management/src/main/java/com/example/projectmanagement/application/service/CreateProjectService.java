package com.example.projectmanagement.application.service;

import com.example.projectmanagement.domain.model.Project;
import com.example.projectmanagement.domain.model.ProjectStatus;
import com.example.projectmanagement.domain.ports.in.CreateProjectUseCase;
import com.example.projectmanagement.domain.ports.out.CurrentUserPort;
import com.example.projectmanagement.domain.ports.out.ProjectRepositoryPort;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateProjectService implements CreateProjectUseCase {

    private final ProjectRepositoryPort projectRepositoryPort;
    private final CurrentUserPort currentUserPort;

    @Override
    public Project createProject(String name) {
        UUID ownerId = currentUserPort.getCurrentUserId();

        Project project = Project.builder()
                .id(UUID.randomUUID())
                .name(name)
                .ownerId(ownerId)
                .status(ProjectStatus.DRAFT)
                .deleted(false)
                .build();

        return projectRepositoryPort.save(project);
    }
}
