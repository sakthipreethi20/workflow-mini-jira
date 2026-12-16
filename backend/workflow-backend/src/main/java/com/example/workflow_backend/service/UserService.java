
package com.example.workflow_backend.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.workflow_backend.entity.Role;
import com.example.workflow_backend.entity.User;
import com.example.workflow_backend.exception.AuthenticationException;
import com.example.workflow_backend.exception.DuplicateEmailException;
import com.example.workflow_backend.repository.RoleRepository;
import com.example.workflow_backend.repository.UserRepository;
import com.example.workflow_backend.dto.DeveloperResponse;
import com.example.workflow_backend.dto.LoginRequest;
import com.example.workflow_backend.dto.RegisterRequest;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            RoleRepository roleRepository) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
    }


public User registerUser(RegisterRequest request) {

    if (userRepository.existsByEmail(request.getEmail())) {
        throw new DuplicateEmailException("Email already registered");
    }

    Role defaultRole = roleRepository.findByName("ROLE_DEVELOPER")
            .orElseThrow(() ->
                new IllegalStateException("Default role not found")
            );

    User user = new User();

    user.setFullName(request.getFullName());
    user.setEmail(request.getEmail());
    user.setPasswordHash(
        passwordEncoder.encode(request.getPassword())
    );

    user.getRoles().add(defaultRole);

    return userRepository.save(user);
}

    

public User loginUser(LoginRequest request) {

    User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() ->
             new AuthenticationException("Invalid email or password")
            );

    if (!passwordEncoder.matches(
            request.getPassword(),
            user.getPasswordHash())) {

    	throw new AuthenticationException("Invalid email or password");
    }

    if (!user.isActive()) {
    	throw new AuthenticationException("Invalid email or password");
    }

    return user;
}
public List<DeveloperResponse> getAllDevelopers() {

    return userRepository.findAll()
            .stream()
            .filter(user -> user.isActive())
            .filter(user -> user.getRoles().stream()
                    .anyMatch(role ->
                        role.getName().equals("ROLE_DEVELOPER")))
            .map(user -> new DeveloperResponse(
                    user.getId(),
                    user.getFullName(),
                    user.getEmail()
            ))
            .toList();
}

}
