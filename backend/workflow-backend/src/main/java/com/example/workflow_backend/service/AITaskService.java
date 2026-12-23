
package com.example.workflow_backend.service;

import org.springframework.stereotype.Service;

import com.example.workflow_backend.dto.AITaskResponse;

@Service
public class AITaskService {

    public AITaskResponse generateTaskDetails(String title) {

        String improvedTitle = title.trim();

        String description =
                "Implement " + improvedTitle
                + ". Ensure the functionality follows the "
                + "application requirements and handles errors properly.";

        String suggestedPriority = "MEDIUM";

        String acceptanceCriteria =
                "1. The functionality works as expected.\n"
                + "2. Input validation is implemented.\n"
                + "3. Appropriate error handling is provided.\n"
                + "4. The implementation is tested successfully.";

        return new AITaskResponse(
                improvedTitle,
                description,
                suggestedPriority,
                acceptanceCriteria
        );
    }
}
