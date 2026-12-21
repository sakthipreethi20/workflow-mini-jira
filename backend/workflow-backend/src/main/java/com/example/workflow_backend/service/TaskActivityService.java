package com.example.workflow_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.workflow_backend.dto.TaskActivityResponse;
import com.example.workflow_backend.entity.Task;
import com.example.workflow_backend.entity.TaskActivity;
import com.example.workflow_backend.entity.User;
import com.example.workflow_backend.exception.ForbiddenException;
import com.example.workflow_backend.exception.ResourceNotFoundException;
import com.example.workflow_backend.repository.TaskActivityRepository;
import com.example.workflow_backend.repository.TaskRepository;
import com.example.workflow_backend.repository.UserRepository;

@Service
public class TaskActivityService {

    private final TaskActivityRepository activityRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskActivityService(
            TaskActivityRepository activityRepository,
            TaskRepository taskRepository,
            UserRepository userRepository) {

        this.activityRepository = activityRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    // VERIFY TASK ACCESS
    private Task getAuthorizedTask(
            Long projectId,
            Long taskId,
            String currentUserEmail,
            boolean isAdmin) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found"));

        if (!task.getProject().getId().equals(projectId)) {
            throw new ResourceNotFoundException(
                    "Task not found in this project");
        }

        boolean isProjectOwner = task.getProject()
                .getOwner()
                .getEmail()
                .equals(currentUserEmail);

        boolean isAssignee = task.getAssignee() != null
                && task.getAssignee().getEmail()
                        .equals(currentUserEmail);

        if (!isAdmin && !isProjectOwner && !isAssignee) {
            throw new ForbiddenException(
                    "You are not authorized to access activity history");
        }

        return task;
    }

    // RECORD ACTIVITY
    @Transactional
    public void recordActivity(
            Long taskId,
            String currentUserEmail,
            String action,
            String details) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found"));

        User user = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (!user.isActive()) {
            throw new ForbiddenException(
                    "Inactive users cannot record activity");
        }

        TaskActivity activity = new TaskActivity();
        activity.setTask(task);
        activity.setUser(user);
        activity.setAction(action);
        activity.setDetails(details);

        activityRepository.save(activity);
    }

    // GET ACTIVITY HISTORY
    @Transactional(readOnly = true)
    public List<TaskActivityResponse> getActivities(
            Long projectId,
            Long taskId,
            String currentUserEmail,
            boolean isAdmin) {

        getAuthorizedTask(
                projectId, taskId, currentUserEmail, isAdmin);

        return activityRepository
                .findByTaskIdOrderByCreatedAtDesc(taskId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // CONVERT ENTITY TO RESPONSE
    private TaskActivityResponse convertToResponse(
            TaskActivity activity) {

        TaskActivityResponse response = new TaskActivityResponse();

        response.setId(activity.getId());
        response.setTaskId(activity.getTask().getId());
        response.setUserId(activity.getUser().getId());
        response.setUserName(activity.getUser().getFullName());
        response.setAction(activity.getAction());
        response.setDetails(activity.getDetails());
        response.setCreatedAt(activity.getCreatedAt());

        return response;
    }
}