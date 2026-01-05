package com.example.projectmanagement.domain.ports.in;

import com.example.projectmanagement.domain.model.Task;
import java.util.List;
import java.util.Optional;

public interface TaskUseCase {
    Task createTask(Task task);

    Optional<Task> getTaskById(Long id);

    List<Task> getTasksByProjectId(Long projectId);

    List<Task> getAllTasks();

    Task updateTask(Long id, Task task);

    void deleteTask(Long id);
}
