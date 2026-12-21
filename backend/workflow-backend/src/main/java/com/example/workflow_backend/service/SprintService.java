
package com.example.workflow_backend.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.workflow_backend.dto.SprintBurndownResponse;
import com.example.workflow_backend.dto.SprintRequest;
import com.example.workflow_backend.dto.SprintResponse;
import com.example.workflow_backend.entity.Project;
import com.example.workflow_backend.entity.Sprint;
import com.example.workflow_backend.entity.SprintStatus;
import com.example.workflow_backend.entity.Task;
import com.example.workflow_backend.entity.TaskActivity;
import com.example.workflow_backend.entity.TaskStatus;
import com.example.workflow_backend.exception.ForbiddenException;
import com.example.workflow_backend.exception.ResourceNotFoundException;
import com.example.workflow_backend.repository.ProjectRepository;
import com.example.workflow_backend.repository.SprintRepository;
import com.example.workflow_backend.repository.TaskActivityRepository;
import com.example.workflow_backend.repository.TaskRepository;

@Service
public class SprintService {

    private final SprintRepository sprintRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final TaskActivityRepository taskActivityRepository;

    public SprintService(
            SprintRepository sprintRepository,
            ProjectRepository projectRepository,
            TaskRepository taskRepository,
            TaskActivityRepository taskActivityRepository) {

        this.sprintRepository = sprintRepository;
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.taskActivityRepository = taskActivityRepository;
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

        boolean isAssignedDeveloper =
                taskRepository.existsByProject_IdAndAssignee_Email(
                        projectId,
                        currentUserEmail);

        if (!isOwner && !isAdmin && !isAssignedDeveloper) {
            throw new ForbiddenException(
                    "You are not authorized to view this project's sprints");
        }

        return sprintRepository.findByProjectId(projectId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }
    

@Transactional(readOnly = true)
public SprintBurndownResponse getSprintBurndown(
        Long projectId,
        Long sprintId,
        String currentUserEmail,
        boolean isAdmin) {

    Sprint sprint = sprintRepository.findById(sprintId)
            .orElseThrow(() ->
                    new ResourceNotFoundException("Sprint not found"));

    Project project = sprint.getProject();

    if (!project.getId().equals(projectId)) {
        throw new ResourceNotFoundException(
                "Sprint not found in this project");
    }

    boolean isOwner = project.getOwner().getEmail()
            .equals(currentUserEmail);

    boolean isAssignedDeveloper =
            taskRepository.existsByProject_IdAndAssignee_Email(
                    projectId,
                    currentUserEmail);

    if (!isOwner && !isAdmin && !isAssignedDeveloper) {
        throw new ForbiddenException(
                "You are not authorized to view this sprint burndown");
    }

    List<Task> tasks = taskRepository.findBySprintId(sprintId);

    List<TaskActivity> activities =
            taskActivityRepository
                    .findByTaskSprintIdOrderByCreatedAtAsc(sprintId);

    LocalDate startDate = sprint.getStartDate();
    LocalDate endDate = sprint.getEndDate();

    long totalDays = ChronoUnit.DAYS.between(
            startDate, endDate);

    List<LocalDate> dates = new ArrayList<>();
    List<Integer> idealRemainingTasks = new ArrayList<>();
    List<Integer> actualRemainingTasks = new ArrayList<>();

    int totalTasks = tasks.size();

    Map<Long, LocalDate> completionDates = activities.stream()
            .filter(activity ->
                    "STATUS_CHANGED".equals(activity.getAction()))
            .filter(activity ->
                    activity.getDetails() != null
                    && activity.getDetails().contains("to DONE"))
            .collect(Collectors.toMap(
                    activity -> activity.getTask().getId(),
                    activity -> activity.getCreatedAt().toLocalDate(),
                    (first, second) ->
                            first.isBefore(second) ? first : second
            ));

    for (int day = 0; day <= totalDays; day++) {

        LocalDate currentDate = startDate.plusDays(day);

        dates.add(currentDate);

        int idealRemaining = totalDays == 0
                ? 0
                : (int) Math.ceil(
                        totalTasks * (totalDays - day)
                                / (double) totalDays);

        idealRemainingTasks.add(idealRemaining);

        long completedTasks = completionDates.values()
                .stream()
                .filter(date ->
                        !date.isAfter(currentDate))
                .count();

        actualRemainingTasks.add(
                Math.max(0, totalTasks - (int) completedTasks)
        );
    }

    int completedTasks = (int) tasks.stream()
            .filter(task -> task.getStatus() == TaskStatus.DONE)
            .count();

    int remainingTasks = totalTasks - completedTasks;

    double completionPercentage = totalTasks == 0
            ? 0.0
            : (completedTasks * 100.0) / totalTasks;
    
 // Calculate current sprint progress status
    LocalDate today = LocalDate.now();

    int currentDayIndex;

    if (today.isBefore(startDate)) {
        currentDayIndex = 0;
    } else if (today.isAfter(endDate)) {
        currentDayIndex = dates.size() - 1;
    } else {
        currentDayIndex = (int) ChronoUnit.DAYS.between(
                startDate, today
        );
    }

    int idealRemaining = idealRemainingTasks.get(currentDayIndex);
    int actualRemaining = actualRemainingTasks.get(currentDayIndex);

    String progressStatus;

    if (actualRemaining < idealRemaining) {
        progressStatus = "AHEAD";
    } else if (actualRemaining > idealRemaining) {
        progressStatus = "BEHIND";
    } else {
        progressStatus = "ON_TRACK";
    }

    return new SprintBurndownResponse(
            sprint.getId(),
            sprint.getName(),
            dates,
            idealRemainingTasks,
            actualRemainingTasks,
            totalTasks,
            completedTasks,
            remainingTasks,
            completionPercentage,
            progressStatus
    );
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

    boolean isAssignedDeveloper =
            taskRepository.existsByProject_IdAndAssignee_Email(
                    project.getId(),
                    currentUserEmail);

    if (!isOwner && !isAdmin && !isAssignedDeveloper) {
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
