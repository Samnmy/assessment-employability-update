package com.example.projectmanagement.application.service;

import com.example.projectmanagement.domain.model.Project;
import com.example.projectmanagement.domain.model.ProjectStatus;
import com.example.projectmanagement.domain.model.Task;
import com.example.projectmanagement.domain.ports.in.ActivateProjectUseCase;
import com.example.projectmanagement.domain.ports.out.AuditLogPort;
import com.example.projectmanagement.domain.ports.out.CurrentUserPort;
import com.example.projectmanagement.domain.ports.out.NotificationPort;
import com.example.projectmanagement.domain.ports.out.ProjectRepositoryPort;
import com.example.projectmanagement.domain.ports.out.TaskRepositoryPort;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ActivateProjectService implements ActivateProjectUseCase {

    private final ProjectRepositoryPort projectRepositoryPort;
    private final TaskRepositoryPort taskRepositoryPort;
    private final CurrentUserPort currentUserPort;
    private final AuditLogPort auditLogPort;
    private final NotificationPort notificationPort;

    @Override
    public Project activateProject(UUID projectId) {
        UUID currentUserId = currentUserPort.getCurrentUserId();
        Project project = projectRepositoryPort.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (!project.getOwnerId().equals(currentUserId)) {
            throw new RuntimeException("Forbidden: Only owner can activate project");
        }

        List<Task> tasks = taskRepositoryPort.findByProjectId(projectId);

        // Rule: A project can only be activated if it has at least ONE active task (not
        // deleted)
        // Note: Assuming "active task" means exists and not deleted. The prompt says
        // "at least ONE active task".
        boolean hasActiveTask = tasks.stream().anyMatch(t -> !t.isDeleted());

        if (!hasActiveTask) {
            throw new RuntimeException("Cannot activate project without active tasks");
        }

        project.setStatus(ProjectStatus.ACTIVE);
        Project savedProject = projectRepositoryPort.save(project);

        auditLogPort.register("PROJECT_ACTIVATED", projectId);
        notificationPort.notify("Project " + project.getName() + " activated.");

        return savedProject;
    }
}
