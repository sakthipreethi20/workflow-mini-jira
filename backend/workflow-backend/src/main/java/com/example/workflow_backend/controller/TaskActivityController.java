package com.example.workflow_backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.workflow_backend.dto.TaskActivityResponse;
import com.example.workflow_backend.service.TaskActivityService;

@RestController
@RequestMapping("/api/projects/{projectId}/tasks/{taskId}/activities")
public class TaskActivityController {

    private final TaskActivityService activityService;

    public TaskActivityController(TaskActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'DEVELOPER')")
    public ResponseEntity<List<TaskActivityResponse>> getActivities(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        List<TaskActivityResponse> activities =
                activityService.getActivities(
                        projectId,
                        taskId,
                        authentication.getName(),
                        isAdmin);

        return ResponseEntity.ok(activities);
    }
}
