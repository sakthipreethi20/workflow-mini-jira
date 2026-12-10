
package com.example.workflow_backend.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HealthController {

    // Public health check API
    @GetMapping("/health")
    public Map<String, String> checkHealth() {

        return Map.of(
            "status", "UP",
            "message", "WorkFlow application is running"
        );
    }

    // JWT-protected health check API
    @GetMapping("/secure")
    public Map<String, String> secureHealth() {

        return Map.of(
            "status", "UP",
            "message", "You are authenticated using JWT"
        );
    }
}
