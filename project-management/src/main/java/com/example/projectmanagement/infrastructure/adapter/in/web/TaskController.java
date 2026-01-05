package com.example.projectmanagement.infrastructure.adapter.in.web;

import com.example.projectmanagement.domain.model.Task;
import com.example.projectmanagement.domain.ports.in.CompleteTaskUseCase;
import com.example.projectmanagement.domain.ports.in.CreateTaskUseCase;
import com.example.projectmanagement.domain.ports.in.GetTasksUseCase;
import com.example.projectmanagement.infrastructure.adapter.in.web.dto.CreateTaskRequest;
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
@RequestMapping("/api")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class TaskController {

    private final CreateTaskUseCase createTaskUseCase;
    private final CompleteTaskUseCase completeTaskUseCase;
    private final GetTasksUseCase getTasksUseCase;

    @Operation(summary = "Create a task in a project")
    @PostMapping("/projects/{projectId}/tasks")
    public ResponseEntity<Task> createTask(@PathVariable UUID projectId, @RequestBody CreateTaskRequest request) {
        return ResponseEntity.ok(createTaskUseCase.createTask(projectId, request.getTitle()));
    }

    @Operation(summary = "Complete a task")
    @PatchMapping("/tasks/{id}/complete")
    public ResponseEntity<Task> completeTask(@PathVariable UUID id) {
        return ResponseEntity.ok(completeTaskUseCase.completeTask(id));
    }

    @Operation(summary = "Get tasks by project")
    @GetMapping("/projects/{projectId}/tasks") // Added this to list tasks cleanly
    public ResponseEntity<List<Task>> getTasks(@PathVariable UUID projectId) {
        return ResponseEntity.ok(getTasksUseCase.getTasksByProject(projectId));
    }
}
