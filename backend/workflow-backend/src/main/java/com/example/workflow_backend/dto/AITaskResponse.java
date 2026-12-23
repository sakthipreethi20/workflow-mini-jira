package com.example.workflow_backend.dto;

public class AITaskResponse {

    private String title;
    private String description;
    private String suggestedPriority;
    private String acceptanceCriteria;

    public AITaskResponse() {
    }

    public AITaskResponse(
            String title,
            String description,
            String suggestedPriority,
            String acceptanceCriteria) {

        this.title = title;
        this.description = description;
        this.suggestedPriority = suggestedPriority;
        this.acceptanceCriteria = acceptanceCriteria;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getSuggestedPriority() {
        return suggestedPriority;
    }

    public String getAcceptanceCriteria() {
        return acceptanceCriteria;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setSuggestedPriority(String suggestedPriority) {
        this.suggestedPriority = suggestedPriority;
    }

    public void setAcceptanceCriteria(String acceptanceCriteria) {
        this.acceptanceCriteria = acceptanceCriteria;
    }
}
