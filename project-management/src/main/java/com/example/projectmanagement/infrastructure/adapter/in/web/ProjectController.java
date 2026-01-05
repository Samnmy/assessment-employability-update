package com.example.projectmanagement.infrastructure.adapter.in.web;

import com.example.projectmanagement.domain.model.Project;
import com.example.projectmanagement.domain.ports.in.ActivateProjectUseCase;
import com.example.projectmanagement.domain.ports.in.CreateProjectUseCase;
import com.example.projectmanagement.domain.ports.in.GetProjectsUseCase;
import com.example.projectmanagement.infrastructure.adapter.in.web.dto.CreateProjectRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class ProjectController {

    private final CreateProjectUseCase createProjectUseCase;
    private final ActivateProjectUseCase activateProjectUseCase;
    private final GetProjectsUseCase getProjectsUseCase;

    @Operation(summary = "Create a new project")
    @PostMapping
    public ResponseEntity<Project> createProject(@RequestBody CreateProjectRequest request) {
        return ResponseEntity.ok(createProjectUseCase.createProject(request.getName()));
    }

    @Operation(summary = "Activate a project")
    @PatchMapping("/{id}/activate")
    public ResponseEntity<Project> activateProject(@PathVariable UUID id) {
        return ResponseEntity.ok(activateProjectUseCase.activateProject(id));
    }

    @Operation(summary = "Get user's projects")
    @GetMapping
    public ResponseEntity<List<Project>> getMyProjects() {
        return ResponseEntity.ok(getProjectsUseCase.getMyProjects());
    }
}
