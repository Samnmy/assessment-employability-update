package com.example.projectmanagement.domain.ports.in;

import com.example.projectmanagement.domain.model.Project;

public interface CreateProjectUseCase {
    Project createProject(String name);
}
