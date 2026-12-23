
package com.example.workflow_backend.controller;


import com.example.workflow_backend.dto.AITaskRequest;
import com.example.workflow_backend.dto.AITaskResponse;
import com.example.workflow_backend.service.AITaskService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai/tasks")
public class AITaskController {

    private final AITaskService aiTaskService;

    public AITaskController(AITaskService aiTaskService) {
        this.aiTaskService = aiTaskService;
    }

    @PostMapping("/generate")
    public ResponseEntity<AITaskResponse> generateTask(
            @Valid @RequestBody AITaskRequest request) {

        AITaskResponse response =
                aiTaskService.generateTaskDetails(request.getTitle());

        return ResponseEntity.ok(response);
    }
}
