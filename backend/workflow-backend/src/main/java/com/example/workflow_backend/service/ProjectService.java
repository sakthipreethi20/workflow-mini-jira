
package com.example.workflow_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.workflow_backend.dto.ProjectResponse;
import com.example.workflow_backend.entity.Project;
import com.example.workflow_backend.entity.User;
import com.example.workflow_backend.exception.AuthenticationException;
import com.example.workflow_backend.exception.ForbiddenException;
import com.example.workflow_backend.exception.ResourceNotFoundException;
import com.example.workflow_backend.repository.ProjectRepository;
import com.example.workflow_backend.repository.TaskRepository;
import com.example.workflow_backend.repository.UserRepository;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    public ProjectService(
            ProjectRepository projectRepository,
            UserRepository userRepository,
            TaskRepository taskRepository) {

        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
    }

    @Transactional
    public ProjectResponse createProject(
            String name,
            String description,
            String ownerEmail) {

        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() ->
                    new IllegalArgumentException("User not found"));

        Project project = new Project();
        project.setName(name);
        project.setDescription(description);
        project.setOwner(owner);

        Project savedProject = projectRepository.save(project);

        return convertToResponse(savedProject);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByOwner(String ownerEmail) {

        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() ->
                    new IllegalArgumentException("User not found"));

        List<Project> projects =
                projectRepository.findByOwnerId(owner.getId());

        return projects.stream()
                .map(this::convertToResponse)
                .toList();
    }
    
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {

        return projectRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }
    
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByAssignedTasks(String developerEmail) {

        return taskRepository.findDistinctByAssignee_Email(developerEmail)
                .stream()
                .map(task -> task.getProject())
                .filter(project -> project != null)
                .distinct()
                .map(this::convertToResponse)
                .toList();
    }
    

@Transactional
public ProjectResponse updateProject(
        Long projectId,
        String name,
        String description,
        String currentUserEmail,
        boolean isAdmin) {

    Project project = projectRepository.findById(projectId)
            .orElseThrow(() ->
                new IllegalArgumentException("Project not found"));

    boolean isOwner = project.getOwner().getEmail()
            .equals(currentUserEmail);

    if (!isOwner && !isAdmin) {
        throw new ForbiddenException(
                "You are not authorized to update this project");
    }

    project.setName(name);
    project.setDescription(description);

    Project updatedProject = projectRepository.save(project);

    return convertToResponse(updatedProject);
}


@Transactional(readOnly = true)
public ProjectResponse getProjectById(
        Long projectId,
        String currentUserEmail,
        boolean isAdmin) {

    Project project = projectRepository.findById(projectId)
            .orElseThrow(() ->
            new ResourceNotFoundException("Project not found"));

    boolean isOwner = project.getOwner().getEmail()
            .equals(currentUserEmail);

    if (!isOwner && !isAdmin) {
        throw new ForbiddenException(
                "You are not authorized to view this project");
    }

    return convertToResponse(project);
}


@Transactional
public void deleteProject(
        Long projectId,
        String currentUserEmail,
        boolean isAdmin) {

    Project project = projectRepository.findById(projectId)
            .orElseThrow(() ->
                new ResourceNotFoundException("Project not found"));

    boolean isOwner = project.getOwner().getEmail()
            .equals(currentUserEmail);

    if (!isOwner && !isAdmin) {
        throw new ForbiddenException(
                "You are not authorized to delete this project");
    }

    projectRepository.delete(project);
}



    private ProjectResponse convertToResponse(Project project) {

        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getOwner().getFullName(),
                project.getOwner().getEmail(),
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }
}
