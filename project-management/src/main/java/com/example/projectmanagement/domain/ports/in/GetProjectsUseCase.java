package com.example.projectmanagement.domain.ports.in;

import com.example.projectmanagement.domain.model.Project;
import java.util.List;

public interface GetProjectsUseCase {
    List<Project> getMyProjects();
}
