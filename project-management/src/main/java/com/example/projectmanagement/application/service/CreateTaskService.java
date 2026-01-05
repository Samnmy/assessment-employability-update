package com.example.projectmanagement.application.service;

import com.example.projectmanagement.domain.model.Project;
import com.example.projectmanagement.domain.model.Task;
import com.example.projectmanagement.domain.ports.in.CreateTaskUseCase;
import com.example.projectmanagement.domain.ports.out.CurrentUserPort;
import com.example.projectmanagement.domain.ports.out.ProjectRepositoryPort;
import com.example.projectmanagement.domain.ports.out.TaskRepositoryPort;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateTaskService implements CreateTaskUseCase {

    private final TaskRepositoryPort taskRepositoryPort;
    private final ProjectRepositoryPort projectRepositoryPort;
    private final CurrentUserPort currentUserPort;

    @Override
    public Task createTask(UUID projectId, String title) {
        UUID currentUserId = currentUserPort.getCurrentUserId();
        Project project = projectRepositoryPort.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (!project.getOwnerId().equals(currentUserId)) {
            throw new RuntimeException("Forbidden: You are not the owner of this project");
        }

        Task task = Task.builder()
                .id(UUID.randomUUID())
                .projectId(projectId)
                .title(title)
                .completed(false)
                .deleted(false)
                .build();

        return taskRepositoryPort.save(task);
    }
}
