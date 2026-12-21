
package com.example.workflow_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.workflow_backend.dto.SprintBurndownResponse;
import com.example.workflow_backend.dto.SprintRequest;
import com.example.workflow_backend.dto.SprintResponse;
import com.example.workflow_backend.dto.SprintStatusRequest;
import com.example.workflow_backend.service.SprintService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/projects/{projectId}/sprints")
public class SprintController {

    private final SprintService sprintService;

    public SprintController(SprintService sprintService) {
        this.sprintService = sprintService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public ResponseEntity<SprintResponse> createSprint(
            @PathVariable Long projectId,
            @Valid @RequestBody SprintRequest request,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_ADMIN"));

        SprintResponse sprint = sprintService.createSprint(
                projectId,
                request,
                authentication.getName(),
                isAdmin
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(sprint);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'DEVELOPER')")
    public ResponseEntity<List<SprintResponse>> getSprints(
            @PathVariable Long projectId,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_ADMIN"));

        List<SprintResponse> sprints =
                sprintService.getSprintsByProject(
                        projectId,
                        authentication.getName(),
                        isAdmin
                );

        return ResponseEntity.ok(sprints);
    }
    

@PatchMapping("/{sprintId}/status")
@PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'DEVELOPER')")
public ResponseEntity<SprintResponse> updateSprintStatus(
        @PathVariable Long sprintId,
        @Valid @RequestBody SprintStatusRequest request,
        Authentication authentication) {

    boolean isAdmin = authentication.getAuthorities().stream()
            .anyMatch(authority ->
                authority.getAuthority().equals("ROLE_ADMIN"));

    SprintResponse updatedSprint = sprintService.updateSprintStatus(
            sprintId,
            request.getStatus(),
            authentication.getName(),
            isAdmin
    );

    return ResponseEntity.ok(updatedSprint);
}

@GetMapping("/{sprintId}/burndown")
@PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'DEVELOPER')")
public ResponseEntity<SprintBurndownResponse> getSprintBurndown(
        @PathVariable Long projectId,
        @PathVariable Long sprintId,
        Authentication authentication) {

    boolean isAdmin = authentication.getAuthorities().stream()
            .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_ADMIN"));

    SprintBurndownResponse response =
            sprintService.getSprintBurndown(
                    projectId,
                    sprintId,
                    authentication.getName(),
                    isAdmin
            );

    return ResponseEntity.ok(response);
}

}
