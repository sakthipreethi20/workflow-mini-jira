
package com.example.workflow_backend.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.workflow_backend.dto.TaskRequest;
import com.example.workflow_backend.dto.TaskResponse;

import com.example.workflow_backend.entity.Task;
import com.example.workflow_backend.entity.TaskStatus;
import com.example.workflow_backend.entity.Project;
import com.example.workflow_backend.entity.Sprint;
import com.example.workflow_backend.entity.User;

import com.example.workflow_backend.repository.TaskRepository;
import com.example.workflow_backend.repository.ProjectRepository;
import com.example.workflow_backend.repository.SprintRepository;
import com.example.workflow_backend.repository.UserRepository;

import com.example.workflow_backend.exception.ResourceNotFoundException;
import com.example.workflow_backend.exception.ForbiddenException;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final SprintRepository sprintRepository;
    private final UserRepository userRepository;

    public TaskService(
            TaskRepository taskRepository,
            ProjectRepository projectRepository,
            SprintRepository sprintRepository,
            UserRepository userRepository) {

        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.sprintRepository = sprintRepository;
        this.userRepository = userRepository;
    }

    // CREATE TASK
    @Transactional
    public TaskResponse createTask(
            Long projectId,
            TaskRequest request,
            String currentUserEmail,
            boolean isAdmin) {

        // 1. Verify project exists
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Project not found"));

        // 2. Verify project ownership
        boolean isOwner = project.getOwner().getEmail()
                .equals(currentUserEmail);

        if (!isOwner && !isAdmin) {
            throw new ForbiddenException(
                    "You are not authorized to create tasks for this project");
        }

        // 3. Create task
        Task task = new Task();

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setStatus(TaskStatus.TODO);
        task.setProject(project);

        // 4. Validate and assign sprint
        if (request.getSprintId() != null) {

            Sprint sprint = sprintRepository.findById(request.getSprintId())
                    .orElseThrow(() ->
                        new ResourceNotFoundException("Sprint not found"));

            if (!sprint.getProject().getId().equals(projectId)) {
                throw new IllegalArgumentException(
                        "Sprint does not belong to this project");
            }

            task.setSprint(sprint);
        }

        // 5. Validate and assign developer
        if (request.getAssigneeId() != null) {

            User assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() ->
                        new ResourceNotFoundException("Assignee not found"));

            boolean isDeveloper = assignee.getRoles().stream()
                    .anyMatch(role ->
                        role.getName().equals("ROLE_DEVELOPER"));

            if (!isDeveloper) {
                throw new IllegalArgumentException(
                        "Tasks can only be assigned to developers");
            }

            task.setAssignee(assignee);
        }
        
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());

        // 6. Save task
        Task savedTask = taskRepository.save(task);

        // 7. Convert entity to response DTO
        return convertToResponse(savedTask);
    }

    // CONVERT TASK ENTITY TO TASK RESPONSE
    private TaskResponse convertToResponse(Task task) {

        TaskResponse response = new TaskResponse();

        response.setId(task.getId());
        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());
        response.setPriority(task.getPriority());
        response.setStatus(task.getStatus());

        response.setProjectId(task.getProject().getId());

        response.setSprintId(
                task.getSprint() != null
                        ? task.getSprint().getId()
                        : null
        );

        response.setAssigneeId(
                task.getAssignee() != null
                        ? task.getAssignee().getId()
                        : null
        );

        response.setCreatedAt(task.getCreatedAt());
        response.setUpdatedAt(task.getUpdatedAt());

        return response;
    }
}
