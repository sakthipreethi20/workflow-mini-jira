package com.example.workflow_backend.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RoleTestController {

    @GetMapping("/api/admin/test")
    public Map<String, String> adminTest() {
        return Map.of("message", "Welcome Admin!");
    }

    @GetMapping("/api/project-manager/test")
    public Map<String, String> projectManagerTest() {
        return Map.of("message", "Welcome Project Manager!");
    }

    @GetMapping("/api/developer/test")
    public Map<String, String> developerTest() {
        return Map.of("message", "Welcome Developer!");
    }
}