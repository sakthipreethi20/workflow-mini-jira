
package com.example.workflow_backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.workflow_backend.dto.TaskRequest;
import com.example.workflow_backend.dto.TaskResponse;
import com.example.workflow_backend.dto.TaskStatusRequest;
import com.example.workflow_backend.dto.UpdateTaskRequest;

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
    private final TaskActivityService taskActivityService;
    private final NotificationService notificationService;

    public TaskService(
            TaskRepository taskRepository,
            ProjectRepository projectRepository,
            SprintRepository sprintRepository,
            UserRepository userRepository,
            TaskActivityService taskActivityService,
            NotificationService notificationService) {

        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.sprintRepository = sprintRepository;
        this.userRepository = userRepository;
        this.taskActivityService = taskActivityService;
        this.notificationService = notificationService;
    }

    // CREATE TASK
    @Transactional
    public TaskResponse createTask(
            Long projectId,
            TaskRequest request,
            String currentUserEmail,
            boolean isAdmin) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found"));

        boolean isOwner = project.getOwner().getEmail()
                .equals(currentUserEmail);

        if (!isOwner && !isAdmin) {
            throw new ForbiddenException(
                    "You are not authorized to create tasks for this project");
        }

        Task task = new Task();

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setStatus(TaskStatus.TODO);
        task.setProject(project);
        task.setDueDate(request.getDueDate());

        // Validate and assign sprint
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

        // Validate and assign developer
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
            if (!assignee.isActive()) {
                throw new IllegalArgumentException(
                        "Cannot assign tasks to inactive developers");
            }

            task.setAssignee(assignee);
        }

        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());

        // Save task
        Task savedTask = taskRepository.save(task);
        
     // Notify developer when task is initially assigned
        if (task.getAssignee() != null) {
            notificationService.createNotification(
                    task.getAssignee(),
                    task,
                    "You have been assigned to task: " + task.getTitle()
            );
        }

        // Record activity
        taskActivityService.recordActivity(
                savedTask.getId(),
                currentUserEmail,
                "TASK_CREATED",
                "Task '" + savedTask.getTitle() + "' was created"
        );

        return convertToResponse(savedTask);
    }

    // CONVERT TASK ENTITY TO TASK RESPONSE
    private TaskResponse convertToResponse(Task task) {

        TaskResponse response = new TaskResponse();

        response.setId(task.getId());
        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());
        response.setPriority(task.getPriority());
        response.setDueDate(task.getDueDate());
        response.setStatus(task.getStatus());

        response.setProjectId(task.getProject().getId());

        response.setSprintId(
                task.getSprint() != null
                        ? task.getSprint().getId()
                        : null
        );

        // Assignee details
        if (task.getAssignee() != null) {

            response.setAssigneeId(task.getAssignee().getId());
            response.setAssigneeName(task.getAssignee().getFullName());
            response.setAssigneeEmail(task.getAssignee().getEmail());

        } else {

            response.setAssigneeId(null);
            response.setAssigneeName(null);
            response.setAssigneeEmail(null);
        }

        response.setCreatedAt(task.getCreatedAt());
        response.setUpdatedAt(task.getUpdatedAt());

        return response;
    }

    // GET TASKS BY PROJECT
 // GET TASKS BY PROJECT
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByProject(
            Long projectId,
            String currentUserEmail,
            boolean isAdmin) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found"));

        boolean isOwner = project.getOwner().getEmail()
                .equals(currentUserEmail);

        if (isAdmin || isOwner) {

            return taskRepository.findByProjectId(projectId)
                    .stream()
                    .map(this::convertToResponse)
                    .toList();
        }

        // Check whether Developer has tasks assigned in this project
        boolean isAssignedDeveloper =
                taskRepository.existsByProject_IdAndAssignee_Email(
                        projectId,
                        currentUserEmail);

        if (!isAssignedDeveloper) {
            throw new ForbiddenException(
                    "You are not authorized to view tasks in this project");
        }

        // Developers can view only their assigned tasks
        return taskRepository
                .findByProject_IdAndAssignee_Email(
                        projectId,
                        currentUserEmail)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // GET TASKS BY SPRINT
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksBySprint(
            Long projectId,
            Long sprintId,
            String currentUserEmail,
            boolean isAdmin) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found"));

        boolean isOwner = project.getOwner().getEmail()
                .equals(currentUserEmail);

        boolean isAssignedDeveloper =
                taskRepository.findBySprintIdAndAssignee_Email(
                        sprintId,
                        currentUserEmail)
                        .stream()
                        .anyMatch(task ->
                                task.getProject().getId().equals(projectId));

        if (!isOwner && !isAdmin && !isAssignedDeveloper) {
            throw new ForbiddenException(
                    "You are not authorized to view tasks in this sprint");
        }

        Sprint sprint = sprintRepository.findById(sprintId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Sprint not found"));

        if (!sprint.getProject().getId().equals(projectId)) {
            throw new IllegalArgumentException(
                    "Sprint does not belong to this project");
        }
        

        if (isAdmin || isOwner) {
            return taskRepository.findBySprintId(sprintId)
                    .stream()
                    .map(this::convertToResponse)
                    .toList();
        }

        // Developers can see only their assigned tasks
        return taskRepository.findBySprintIdAndAssignee_Email(
                        sprintId,
                        currentUserEmail)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // GET TASKS BY ASSIGNEE
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByAssignee(
            Long projectId,
            Long assigneeId,
            String currentUserEmail,
            boolean isAdmin) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found"));

        boolean isOwner = project.getOwner().getEmail()
                .equals(currentUserEmail);

        if (!isOwner && !isAdmin) {
            throw new ForbiddenException(
                    "You are not authorized to view tasks");
        }

        return taskRepository.findByProjectId(projectId)
                .stream()
                .filter(task -> task.getAssignee() != null
                        && task.getAssignee().getId().equals(assigneeId))
                .map(this::convertToResponse)
                .toList();
    }

    // ASSIGN TASK TO SPRINT
    @Transactional
    public TaskResponse assignTaskToSprint(
            Long projectId,
            Long taskId,
            Long sprintId,
            String currentUserEmail,
            boolean isAdmin) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found"));

        boolean isOwner = project.getOwner().getEmail()
                .equals(currentUserEmail);

        if (!isOwner && !isAdmin) {
            throw new ForbiddenException(
                    "You are not authorized to update tasks for this project");
        }

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found"));

        if (!task.getProject().getId().equals(projectId)) {
            throw new IllegalArgumentException(
                    "Task does not belong to this project");
        }

        Sprint sprint = sprintRepository.findById(sprintId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Sprint not found"));

        if (!sprint.getProject().getId().equals(projectId)) {
            throw new IllegalArgumentException(
                    "Sprint does not belong to the project");
        }

        task.setSprint(sprint);
        task.setUpdatedAt(LocalDateTime.now());

        Task updatedTask = taskRepository.save(task);

        return convertToResponse(updatedTask);
    }

    // UPDATE TASK STATUS
    @Transactional
    public TaskResponse updateTaskStatus(
            Long projectId,
            Long taskId,
            TaskStatusRequest request,
            String currentUserEmail,
            boolean isAdmin) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found"));

        if (!task.getProject().getId().equals(projectId)) {
            throw new IllegalArgumentException(
                    "Task does not belong to this project");
        }

        boolean isProjectOwner = task.getProject().getOwner()
                .getEmail().equals(currentUserEmail);

        boolean isAssignee = task.getAssignee() != null
                && task.getAssignee().getEmail().equals(currentUserEmail);

        if (!isAdmin && !isProjectOwner && !isAssignee) {
            throw new ForbiddenException(
                    "You are not authorized to update this task");
        }

        TaskStatus currentStatus = task.getStatus();
        TaskStatus newStatus = request.getStatus();

        // Validate status transition
        if (currentStatus == TaskStatus.TODO
                && newStatus != TaskStatus.IN_PROGRESS) {
            throw new IllegalArgumentException(
                    "TODO tasks can only move to IN_PROGRESS");
        }

        if (currentStatus == TaskStatus.IN_PROGRESS
                && newStatus != TaskStatus.DONE) {
            throw new IllegalArgumentException(
                    "IN_PROGRESS tasks can only move to DONE");
        }

        if (currentStatus == TaskStatus.DONE) {
            throw new IllegalArgumentException(
                    "Completed tasks cannot be updated");
        }

        task.setStatus(newStatus);
        task.setUpdatedAt(LocalDateTime.now());

        Task updatedTask = taskRepository.save(task);

        // Record status change
        taskActivityService.recordActivity(
                updatedTask.getId(),
                currentUserEmail,
                "STATUS_CHANGED",
                "Task status changed from " + currentStatus
                        + " to " + newStatus
        );

        return convertToResponse(updatedTask);
    }

    // UPDATE TASK DETAILS
    @Transactional
    public TaskResponse updateTask(
            Long projectId,
            Long taskId,
            UpdateTaskRequest request,
            String currentUserEmail,
            boolean isAdmin) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found"));

        boolean isOwner = project.getOwner().getEmail()
                .equals(currentUserEmail);

        if (!isOwner && !isAdmin) {
            throw new ForbiddenException(
                    "You are not authorized to update tasks for this project");
        }

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found"));

        if (!task.getProject().getId().equals(projectId)) {
            throw new IllegalArgumentException(
                    "Task does not belong to this project");
        }

        // Capture old values before updating
        String oldTitle = task.getTitle();
        String oldDescription = task.getDescription();
        String oldPriority = task.getPriority().toString();
        String oldDueDate = String.valueOf(task.getDueDate());

        String oldAssignee = task.getAssignee() != null
                ? task.getAssignee().getFullName()
                : "Unassigned";
        User oldAssigneeUser = task.getAssignee();

        // Update task details
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());

        // Update developer assignment
        if (request.getAssigneeId() != null) {

            User assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Developer not found"));

            boolean isDeveloper = assignee.getRoles().stream()
                    .anyMatch(role ->
                            role.getName().equals("ROLE_DEVELOPER"));

            if (!isDeveloper) {
                throw new IllegalArgumentException(
                        "Tasks can only be assigned to developers");
            }

            if (!assignee.isActive()) {
                throw new IllegalArgumentException(
                        "Cannot assign tasks to inactive developers");
            }

            task.setAssignee(assignee);

        } else {
            task.setAssignee(null);
        }

        task.setUpdatedAt(LocalDateTime.now());

        Task updatedTask = taskRepository.save(task);
        
     // Notify developer when newly assigned or reassigned
        User newAssigneeUser = updatedTask.getAssignee();

        if (newAssigneeUser != null &&
                (oldAssigneeUser == null ||
                 !oldAssigneeUser.getId().equals(newAssigneeUser.getId()))) {

            String message = oldAssigneeUser == null
                    ? "You have been assigned to task: " + updatedTask.getTitle()
                    : "Task has been reassigned to you: " + updatedTask.getTitle();

            notificationService.createNotification(
                    newAssigneeUser,
                    updatedTask,
                    message
            );
        }

        // Record title change
        if (!Objects.equals(oldTitle, updatedTask.getTitle())) {
            taskActivityService.recordActivity(
                    updatedTask.getId(),
                    currentUserEmail,
                    "TITLE_CHANGED",
                    "Title changed from '" + oldTitle
                            + "' to '" + updatedTask.getTitle() + "'"
            );
        }

        // Record description change
        if (!Objects.equals(oldDescription, updatedTask.getDescription())) {
            taskActivityService.recordActivity(
                    updatedTask.getId(),
                    currentUserEmail,
                    "DESCRIPTION_CHANGED",
                    "Task description was updated"
            );
        }

        // Record priority change
        if (!oldPriority.equals(updatedTask.getPriority().toString())) {
            taskActivityService.recordActivity(
                    updatedTask.getId(),
                    currentUserEmail,
                    "PRIORITY_CHANGED",
                    "Priority changed from " + oldPriority
                            + " to " + updatedTask.getPriority()
            );
        }

        // Record due date change
        if (!oldDueDate.equals(String.valueOf(updatedTask.getDueDate()))) {
            taskActivityService.recordActivity(
                    updatedTask.getId(),
                    currentUserEmail,
                    "DUE_DATE_CHANGED",
                    "Due date changed from " + oldDueDate
                            + " to " + updatedTask.getDueDate()
            );
        }

        // Record developer assignment change
        String newAssignee = updatedTask.getAssignee() != null
                ? updatedTask.getAssignee().getFullName()
                : "Unassigned";

        if (!oldAssignee.equals(newAssignee)) {
            taskActivityService.recordActivity(
                    updatedTask.getId(),
                    currentUserEmail,
                    "ASSIGNEE_CHANGED",
                    "Assignee changed from " + oldAssignee
                            + " to " + newAssignee
            );
        }

        return convertToResponse(updatedTask);
    }

    // DELETE TASK
    @Transactional
    public void deleteTask(
            Long projectId,
            Long taskId,
            String currentUserEmail,
            boolean isAdmin) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found"));

        boolean isOwner = project.getOwner().getEmail()
                .equals(currentUserEmail);

        if (!isOwner && !isAdmin) {
            throw new ForbiddenException(
                    "You are not authorized to delete tasks for this project");
        }

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found"));

        if (!task.getProject().getId().equals(projectId)) {
            throw new IllegalArgumentException(
                    "Task does not belong to this project");
        }

        taskRepository.delete(task);
    }
}
