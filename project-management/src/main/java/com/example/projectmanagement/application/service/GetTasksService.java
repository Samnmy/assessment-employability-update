package com.example.projectmanagement.application.service;

import com.example.projectmanagement.domain.model.Task;
import com.example.projectmanagement.domain.ports.in.GetTasksUseCase;
import com.example.projectmanagement.domain.ports.out.TaskRepositoryPort;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetTasksService implements GetTasksUseCase {

    private final TaskRepositoryPort taskRepositoryPort;

    @Override
    public List<Task> getTasksByProject(UUID projectId) {
        return taskRepositoryPort.findByProjectId(projectId);
    }
}
