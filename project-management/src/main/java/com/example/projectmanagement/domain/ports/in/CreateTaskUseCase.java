package com.example.projectmanagement.domain.ports.in;

import com.example.projectmanagement.domain.model.Task;
import java.util.UUID;

public interface CreateTaskUseCase {
    Task createTask(UUID projectId, String title);
}
