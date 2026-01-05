package com.example.projectmanagement.infrastructure.adapter.out.persistence;

import com.example.projectmanagement.domain.model.Task;
import com.example.projectmanagement.domain.ports.out.TaskRepositoryPort;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TaskPersistenceAdapter implements TaskRepositoryPort {

    private final JpaTaskRepository jpaTaskRepository;

    @Override
    public Task save(Task task) {
        TaskEntity entity = toEntity(task);
        return toDomain(jpaTaskRepository.save(entity));
    }

    @Override
    public Optional<Task> findById(UUID id) {
        return jpaTaskRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Task> findByProjectId(UUID projectId) {
        return jpaTaskRepository.findByProjectId(projectId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(UUID id) {
        jpaTaskRepository.deleteById(id);
    }

    private TaskEntity toEntity(Task task) {
        return TaskEntity.builder()
                .id(task.getId())
                .projectId(task.getProjectId())
                .title(task.getTitle())
                .completed(task.isCompleted())
                .deleted(task.isDeleted())
                .build();
    }

    private Task toDomain(TaskEntity entity) {
        return Task.builder()
                .id(entity.getId())
                .projectId(entity.getProjectId())
                .title(entity.getTitle())
                .completed(entity.isCompleted())
                .deleted(entity.isDeleted())
                .build();
    }
}
