package com.example.projectmanagement.application.service;

import com.example.projectmanagement.domain.model.Project;
import com.example.projectmanagement.domain.model.Task;
import com.example.projectmanagement.domain.ports.out.AuditLogPort;
import com.example.projectmanagement.domain.ports.out.CurrentUserPort;
import com.example.projectmanagement.domain.ports.out.NotificationPort;
import com.example.projectmanagement.domain.ports.out.ProjectRepositoryPort;
import com.example.projectmanagement.domain.ports.out.TaskRepositoryPort;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class CompleteTaskServiceTest {

    @Mock
    private TaskRepositoryPort taskRepositoryPort;
    @Mock
    private ProjectRepositoryPort projectRepositoryPort;
    @Mock
    private CurrentUserPort currentUserPort;
    @Mock
    private AuditLogPort auditLogPort;
    @Mock
    private NotificationPort notificationPort;

    @InjectMocks
    private CompleteTaskService completeTaskService;

    @Test
    void CompleteTask_AlreadyCompleted_ShouldFail() {
        UUID ownerId = UUID.randomUUID();
        UUID taskId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        Task task = Task.builder().id(taskId).projectId(projectId).completed(true).build();
        Project project = Project.builder().id(projectId).ownerId(ownerId).build();

        Mockito.when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);
        Mockito.when(taskRepositoryPort.findById(taskId)).thenReturn(Optional.of(task));
        Mockito.when(projectRepositoryPort.findById(projectId)).thenReturn(Optional.of(project));

        Assertions.assertThrows(RuntimeException.class, () -> completeTaskService.completeTask(taskId));
    }

    @Test
    void CompleteTask_ShouldGenerateAuditAndNotification() {
        UUID ownerId = UUID.randomUUID();
        UUID taskId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        Task task = Task.builder().id(taskId).projectId(projectId).completed(false).build();
        Project project = Project.builder().id(projectId).ownerId(ownerId).build();

        Mockito.when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);
        Mockito.when(taskRepositoryPort.findById(taskId)).thenReturn(Optional.of(task));
        Mockito.when(projectRepositoryPort.findById(projectId)).thenReturn(Optional.of(project));
        Mockito.when(taskRepositoryPort.save(Mockito.any(Task.class))).thenAnswer(i -> i.getArguments()[0]);

        Task result = completeTaskService.completeTask(taskId);

        Assertions.assertTrue(result.isCompleted());
        Mockito.verify(auditLogPort).register("TASK_COMPLETED", taskId);
        Mockito.verify(notificationPort).notify(Mockito.contains("completed"));
    }
}
