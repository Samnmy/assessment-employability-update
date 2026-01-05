package com.example.projectmanagement.domain.ports.in;

import com.example.projectmanagement.domain.model.Project;
import java.util.List;
import java.util.Optional;

public interface ProjectUseCase {
    Project createProject(Project project);

    Optional<Project> getProjectById(Long id);

    List<Project> getAllProjects();

    Project updateProject(Long id, Project project);

    void deleteProject(Long id);
}
