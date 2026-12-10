
package com.example.workflow_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.workflow_backend.dto.SprintRequest;
import com.example.workflow_backend.dto.SprintResponse;
import com.example.workflow_backend.entity.Project;
import com.example.workflow_backend.entity.Sprint;
import com.example.workflow_backend.entity.SprintStatus;
import com.example.workflow_backend.exception.ForbiddenException;
import com.example.workflow_backend.exception.ResourceNotFoundException;
import com.example.workflow_backend.repository.ProjectRepository;
import com.example.workflow_backend.repository.SprintRepository;

@Service
public class SprintService {

    private final SprintRepository sprintRepository;
    private final ProjectRepository projectRepository;

    public SprintService(
            SprintRepository sprintRepository,
            ProjectRepository projectRepository) {
        this.sprintRepository = sprintRepository;
        this.projectRepository = projectRepository;
    }

    @Transactional
    public SprintResponse createSprint(
            Long projectId,
            SprintRequest request,
            String currentUserEmail,
            boolean isAdmin) {

        if (projectId == null) {
            throw new IllegalArgumentException("Project ID is required");
        }

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Project not found"));
        
        boolean isOwner = project.getOwner().getEmail()
                .equals(currentUserEmail);

        if (!isOwner && !isAdmin) {
            throw new ForbiddenException(
                    "You are not authorized to create a sprint for this project");
        }

        if (!request.hasValidDateRange()) {
            throw new IllegalArgumentException(
                    "Sprint end date must be after start date");
        }

        Sprint sprint = new Sprint();
        sprint.setName(request.getName());
        sprint.setGoal(request.getGoal());
        sprint.setStartDate(request.getStartDate());
        sprint.setEndDate(request.getEndDate());
        sprint.setProject(project);
        sprint.setStatus(SprintStatus.PLANNED);

        Sprint savedSprint = sprintRepository.save(sprint);

        return convertToResponse(savedSprint);
    }

    @Transactional(readOnly = true)
    public List<SprintResponse> getSprintsByProject(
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
                    "You are not authorized to view this project's sprints");
        }

        return sprintRepository.findByProjectId(projectId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }
    

@Transactional
public SprintResponse updateSprintStatus(
        Long sprintId,
        SprintStatus newStatus,
        String currentUserEmail,
        boolean isAdmin) {

    Sprint sprint = sprintRepository.findById(sprintId)
            .orElseThrow(() ->
                new ResourceNotFoundException("Sprint not found"));

    Project project = sprint.getProject();

    boolean isOwner = project.getOwner().getEmail()
            .equals(currentUserEmail);

    if (!isOwner && !isAdmin) {
        throw new ForbiddenException(
                "You are not authorized to update this sprint");
    }

    if (sprint.getStatus() == SprintStatus.COMPLETED) {
        throw new IllegalArgumentException(
                "Completed sprints cannot be changed");
    }

    if (newStatus == SprintStatus.ACTIVE
            && sprintRepository.existsByProjectIdAndStatus(
                    project.getId(), SprintStatus.ACTIVE)) {
        throw new IllegalArgumentException(
                "This project already has an active sprint");
    }

    if (sprint.getStatus() == SprintStatus.PLANNED
            && newStatus == SprintStatus.COMPLETED) {
        throw new IllegalArgumentException(
                "A planned sprint cannot be completed directly");
    }

    if (sprint.getStatus() == SprintStatus.ACTIVE
            && newStatus == SprintStatus.PLANNED) {
        throw new IllegalArgumentException(
                "An active sprint cannot return to planned status");
    }

    sprint.setStatus(newStatus);

    Sprint updatedSprint = sprintRepository.save(sprint);

    return convertToResponse(updatedSprint);
}


    private SprintResponse convertToResponse(Sprint sprint) {
        return new SprintResponse(
                sprint.getId(),
                sprint.getName(),
                sprint.getGoal(),
                sprint.getStartDate(),
                sprint.getEndDate(),
                sprint.getStatus(),
                sprint.getProject().getId(),
                sprint.getProject().getName(),
                sprint.getCreatedAt(),
                sprint.getUpdatedAt()
        );
    }
}
