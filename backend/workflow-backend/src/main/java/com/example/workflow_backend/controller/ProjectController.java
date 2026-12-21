
package com.example.workflow_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.workflow_backend.dto.ProjectRequest;
import com.example.workflow_backend.dto.ProjectResponse;
import com.example.workflow_backend.dto.UpdateProjectRequest;
import com.example.workflow_backend.service.ProjectService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody ProjectRequest request,
            Authentication authentication)  {

        ProjectResponse project = projectService.createProject(
                request.getName(),
                request.getDescription(),
                authentication.getName()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(project);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'DEVELOPER')")
    public ResponseEntity<List<ProjectResponse>> getMyProjects(
            Authentication authentication) {

        String email = authentication.getName();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_ADMIN"));

        boolean isProjectManager = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_PROJECT_MANAGER"));

        List<ProjectResponse> projects;

        if (isAdmin) {
            projects = projectService.getAllProjects();
        } else if (isProjectManager) {
            projects = projectService.getProjectsByOwner(email);
        } else {
            projects = projectService.getProjectsByAssignedTasks(email);
        }

        return ResponseEntity.ok(projects);
    }
    

@PutMapping("/{id}")
@PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
public ResponseEntity<ProjectResponse> updateProject(
        @PathVariable Long id,
        @Valid @RequestBody UpdateProjectRequest request,
        Authentication authentication) {

    boolean isAdmin = authentication.getAuthorities().stream()
            .anyMatch(authority ->
                authority.getAuthority().equals("ROLE_ADMIN"));

    ProjectResponse updatedProject = projectService.updateProject(
            id,
            request.getName(),
            request.getDescription(),
            authentication.getName(),
            isAdmin
    );

    return ResponseEntity.ok(updatedProject);
}


@GetMapping("/{id}")
@PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
public ResponseEntity<ProjectResponse> getProjectById(
        @PathVariable Long id,
        Authentication authentication) {

    boolean isAdmin = authentication.getAuthorities().stream()
            .anyMatch(authority ->
                authority.getAuthority().equals("ROLE_ADMIN"));

    ProjectResponse project = projectService.getProjectById(
            id,
            authentication.getName(),
            isAdmin
    );

    return ResponseEntity.ok(project);
}


@DeleteMapping("/{id}")
@PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
public ResponseEntity<Void> deleteProject(
        @PathVariable Long id,
        Authentication authentication) {

    boolean isAdmin = authentication.getAuthorities().stream()
            .anyMatch(authority ->
                authority.getAuthority().equals("ROLE_ADMIN"));

    projectService.deleteProject(
            id,
            authentication.getName(),
            isAdmin
    );

    return ResponseEntity.noContent().build();
}

}
