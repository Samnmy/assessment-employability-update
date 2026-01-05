package com.example.projectmanagement.domain.ports.in;

import com.example.projectmanagement.domain.model.Task;
import java.util.List;
import java.util.UUID;

public interface GetTasksUseCase {
    List<Task> getTasksByProject(UUID projectId);
}
