
package com.example.workflow_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.workflow_backend.dto.TaskRequest;
import com.example.workflow_backend.dto.TaskResponse;
import com.example.workflow_backend.dto.TaskStatusRequest;
import com.example.workflow_backend.dto.UpdateTaskRequest;
import com.example.workflow_backend.service.TaskService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/projects/{projectId}/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public ResponseEntity<TaskResponse> createTask(
            @PathVariable Long projectId,
            @Valid @RequestBody TaskRequest request,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_ADMIN"));

        TaskResponse task = taskService.createTask(
                projectId,
                request,
                authentication.getName(),
                isAdmin
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(task);
    }
    
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'DEVELOPER')")
    public ResponseEntity<List<TaskResponse>> getTasksByProject(
            @PathVariable Long projectId,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        List<TaskResponse> tasks = taskService.getTasksByProject(
                projectId, authentication.getName(), isAdmin);

        return ResponseEntity.ok(tasks);
    }
    
    @GetMapping("/sprint/{sprintId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'DEVELOPER')")
    public ResponseEntity<List<TaskResponse>> getTasksBySprint(
            @PathVariable Long projectId,
            @PathVariable Long sprintId,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        List<TaskResponse> tasks = taskService.getTasksBySprint(
                projectId, sprintId, authentication.getName(), isAdmin);

        return ResponseEntity.ok(tasks);
    }
    
    @GetMapping("/assignee/{assigneeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public ResponseEntity<List<TaskResponse>> getTasksByAssignee(
            @PathVariable Long projectId,
            @PathVariable Long assigneeId,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        List<TaskResponse> tasks = taskService.getTasksByAssignee(
                projectId, assigneeId, authentication.getName(), isAdmin);

        return ResponseEntity.ok(tasks);
    }
    
    @PatchMapping("/{taskId}/sprint/{sprintId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public ResponseEntity<TaskResponse> assignTaskToSprint(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @PathVariable Long sprintId,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        TaskResponse updatedTask = taskService.assignTaskToSprint(
                projectId,
                taskId,
                sprintId,
                authentication.getName(),
                isAdmin
        );

        return ResponseEntity.ok(updatedTask);
    }
    
    @PatchMapping("/{taskId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'DEVELOPER')")
    public ResponseEntity<TaskResponse> updateTaskStatus(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @Valid @RequestBody TaskStatusRequest request,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        TaskResponse updatedTask = taskService.updateTaskStatus(
                projectId,
                taskId,
                request,
                authentication.getName(),
                isAdmin
        );

        return ResponseEntity.ok(updatedTask);
    }
    

    @PutMapping("/{taskId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @Valid @RequestBody UpdateTaskRequest request,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_ADMIN"));

        TaskResponse updatedTask = taskService.updateTask(
                projectId,
                taskId,
                request,
                authentication.getName(),
                isAdmin
        );

        return ResponseEntity.ok(updatedTask);
    }
    

    // DELETE TASK
    @DeleteMapping("/{taskId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_ADMIN"));

        taskService.deleteTask(
                projectId,
                taskId,
                authentication.getName(),
                isAdmin
        );

        return ResponseEntity.noContent().build();
    }


}
