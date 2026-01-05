package com.example.projectmanagement.infrastructure.adapter.out.persistence;

import com.example.projectmanagement.domain.model.Project;
import com.example.projectmanagement.domain.ports.out.ProjectRepositoryPort;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProjectPersistenceAdapter implements ProjectRepositoryPort {

    private final JpaProjectRepository jpaProjectRepository;

    @Override
    public Project save(Project project) {
        ProjectEntity entity = toEntity(project);
        return toDomain(jpaProjectRepository.save(entity));
    }

    @Override
    public Optional<Project> findById(UUID id) {
        return jpaProjectRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Project> findAll() {
        return jpaProjectRepository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Project> findByOwnerId(UUID ownerId) {
        return jpaProjectRepository.findByOwnerId(ownerId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(UUID id) {
        jpaProjectRepository.deleteById(id);
    }

    private ProjectEntity toEntity(Project project) {
        return ProjectEntity.builder()
                .id(project.getId())
                .ownerId(project.getOwnerId())
                .name(project.getName())
                .status(project.getStatus())
                .deleted(project.isDeleted())
                .build();
    }

    private Project toDomain(ProjectEntity entity) {
        return Project.builder()
                .id(entity.getId())
                .ownerId(entity.getOwnerId())
                .name(entity.getName())
                .status(entity.getStatus())
                .deleted(entity.isDeleted())
                .build();
    }
}
