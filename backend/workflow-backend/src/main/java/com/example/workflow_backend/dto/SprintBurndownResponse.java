
package com.example.workflow_backend.dto;

import java.time.LocalDate;
import java.util.List;

public class SprintBurndownResponse {

    private Long sprintId;
    private String sprintName;

    private List<LocalDate> dates;
    private List<Integer> idealRemainingTasks;
    private List<Integer> actualRemainingTasks;

    // Sprint Analytics
    private int totalTasks;
    private int completedTasks;
    private int remainingTasks;
    private double completionPercentage;
    private String progressStatus;

    public SprintBurndownResponse(
            Long sprintId,
            String sprintName,
            List<LocalDate> dates,
            List<Integer> idealRemainingTasks,
            List<Integer> actualRemainingTasks,
            int totalTasks,
            int completedTasks,
            int remainingTasks,
            double completionPercentage,
            String progressStatus) {

        this.sprintId = sprintId;
        this.sprintName = sprintName;
        this.dates = dates;
        this.idealRemainingTasks = idealRemainingTasks;
        this.actualRemainingTasks = actualRemainingTasks;
        this.totalTasks = totalTasks;
        this.completedTasks = completedTasks;
        this.remainingTasks = remainingTasks;
        this.completionPercentage = completionPercentage;
        this.progressStatus = progressStatus;
    }

    public String getProgressStatus() {
        return progressStatus;
    }
    
    public Long getSprintId() {
        return sprintId;
    }

    public String getSprintName() {
        return sprintName;
    }

    public List<LocalDate> getDates() {
        return dates;
    }

    public List<Integer> getIdealRemainingTasks() {
        return idealRemainingTasks;
    }

    public List<Integer> getActualRemainingTasks() {
        return actualRemainingTasks;
    }

    public int getTotalTasks() {
        return totalTasks;
    }

    public int getCompletedTasks() {
        return completedTasks;
    }

    public int getRemainingTasks() {
        return remainingTasks;
    }

    public double getCompletionPercentage() {
        return completionPercentage;
    }
}
