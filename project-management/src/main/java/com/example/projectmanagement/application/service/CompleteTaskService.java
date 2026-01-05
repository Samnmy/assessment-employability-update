package com.example.projectmanagement.application.service;

import com.example.projectmanagement.domain.model.Project;
import com.example.projectmanagement.domain.model.Task;
import com.example.projectmanagement.domain.ports.in.CompleteTaskUseCase;
import com.example.projectmanagement.domain.ports.out.AuditLogPort;
import com.example.projectmanagement.domain.ports.out.CurrentUserPort;
import com.example.projectmanagement.domain.ports.out.NotificationPort;
import com.example.projectmanagement.domain.ports.out.ProjectRepositoryPort;
import com.example.projectmanagement.domain.ports.out.TaskRepositoryPort;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompleteTaskService implements CompleteTaskUseCase {

    private final TaskRepositoryPort taskRepositoryPort;
    private final ProjectRepositoryPort projectRepositoryPort;
    private final CurrentUserPort currentUserPort;
    private final AuditLogPort auditLogPort;
    private final NotificationPort notificationPort;

    @Override
    public Task completeTask(UUID taskId) {
        UUID currentUserId = currentUserPort.getCurrentUserId();
        Task task = taskRepositoryPort.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        Project project = projectRepositoryPort.findById(task.getProjectId())
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (!project.getOwnerId().equals(currentUserId)) {
            throw new RuntimeException("Forbidden: Only owner can complete tasks");
        }

        if (task.isCompleted()) {
            throw new RuntimeException("Task is already completed");
        }

        task.setCompleted(true);
        Task savedTask = taskRepositoryPort.save(task);

        auditLogPort.register("TASK_COMPLETED", taskId);
        notificationPort.notify("Task " + task.getTitle() + " completed.");

        return savedTask;
    }
}
