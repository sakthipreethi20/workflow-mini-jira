
package com.example.workflow_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.example.workflow_backend.dto.DeveloperResponse;
import com.example.workflow_backend.dto.LoginRequest;
import com.example.workflow_backend.dto.LoginResponse;
import com.example.workflow_backend.dto.RegisterRequest;
import com.example.workflow_backend.entity.User;
import com.example.workflow_backend.service.JwtService;
import com.example.workflow_backend.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final JwtService jwtService;

    public UserController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(
            @Valid @RequestBody RegisterRequest request) {

        userService.registerUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("User registered successfully");
    }
    


@PostMapping("/login")
public ResponseEntity<LoginResponse> loginUser(
        @Valid @RequestBody LoginRequest request) {

    User user = userService.loginUser(request);

    String token = jwtService.generateToken(
            user.getEmail(),
            user.getRoles()
    );

    LoginResponse response = new LoginResponse(
            user.getId(),
            user.getFullName(),
            user.getEmail(),
            "Login successful",
            token
    );

    return ResponseEntity.ok(response);
}


@GetMapping("/developers")
@PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
public ResponseEntity<List<DeveloperResponse>> getAllDevelopers() {

    List<DeveloperResponse> developers =
            userService.getAllDevelopers();

    return ResponseEntity.ok(developers);
}


}
