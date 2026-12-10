
package com.example.workflow_backend.dto;

import com.example.workflow_backend.entity.SprintStatus;
import jakarta.validation.constraints.NotNull;

public class SprintStatusRequest {

    @NotNull(message = "Sprint status is required")
    private SprintStatus status;

    public SprintStatus getStatus() {
        return status;
    }

    public void setStatus(SprintStatus status) {
        this.status = status;
    }
}
