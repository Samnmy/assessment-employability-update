package com.example.projectmanagement.application.service;

import com.example.projectmanagement.domain.model.Project;
import com.example.projectmanagement.domain.model.ProjectStatus;
import com.example.projectmanagement.domain.model.Task;
import com.example.projectmanagement.domain.ports.out.AuditLogPort;
import com.example.projectmanagement.domain.ports.out.CurrentUserPort;
import com.example.projectmanagement.domain.ports.out.NotificationPort;
import com.example.projectmanagement.domain.ports.out.ProjectRepositoryPort;
import com.example.projectmanagement.domain.ports.out.TaskRepositoryPort;
import java.util.Collections;
import java.util.List;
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
public class ActivateProjectServiceTest {

    @Mock
    private ProjectRepositoryPort projectRepositoryPort;
    @Mock
    private TaskRepositoryPort taskRepositoryPort;
    @Mock
    private CurrentUserPort currentUserPort;
    @Mock
    private AuditLogPort auditLogPort;
    @Mock
    private NotificationPort notificationPort;

    @InjectMocks
    private ActivateProjectService activateProjectService;

    @Test
    void ActivateProject_WithTasks_ShouldSucceed() {
        UUID ownerId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        Project project = Project.builder()
                .id(projectId).ownerId(ownerId).status(ProjectStatus.DRAFT).build();
        Task task = Task.builder().id(UUID.randomUUID()).projectId(projectId).deleted(false).build();

        Mockito.when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);
        Mockito.when(projectRepositoryPort.findById(projectId)).thenReturn(Optional.of(project));
        Mockito.when(taskRepositoryPort.findByProjectId(projectId)).thenReturn(List.of(task));
        Mockito.when(projectRepositoryPort.save(Mockito.any(Project.class))).thenAnswer(i -> i.getArguments()[0]);

        Project result = activateProjectService.activateProject(projectId);

        Assertions.assertEquals(ProjectStatus.ACTIVE, result.getStatus());
        Mockito.verify(auditLogPort).register("PROJECT_ACTIVATED", projectId);
    }

    @Test
    void ActivateProject_WithoutTasks_ShouldFail() {
        UUID ownerId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        Project project = Project.builder().id(projectId).ownerId(ownerId).status(ProjectStatus.DRAFT).build();

        Mockito.when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);
        Mockito.when(projectRepositoryPort.findById(projectId)).thenReturn(Optional.of(project));
        Mockito.when(taskRepositoryPort.findByProjectId(projectId)).thenReturn(Collections.emptyList());

        Assertions.assertThrows(RuntimeException.class, () -> activateProjectService.activateProject(projectId));
    }

    @Test
    void ActivateProject_ByNonOwner_ShouldFail() {
        UUID ownerId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        Project project = Project.builder().id(projectId).ownerId(ownerId).build();

        Mockito.when(currentUserPort.getCurrentUserId()).thenReturn(otherUserId);
        Mockito.when(projectRepositoryPort.findById(projectId)).thenReturn(Optional.of(project));

        Assertions.assertThrows(RuntimeException.class, () -> activateProjectService.activateProject(projectId));
    }
}
