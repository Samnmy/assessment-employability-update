package com.example.projectmanagement.domain.ports.in;

import com.example.projectmanagement.domain.model.Project;
import java.util.UUID;

public interface ActivateProjectUseCase {
    Project activateProject(UUID projectId);
}
