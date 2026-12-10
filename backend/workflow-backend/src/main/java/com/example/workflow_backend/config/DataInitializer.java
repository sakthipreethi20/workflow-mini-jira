
package com.example.workflow_backend.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.workflow_backend.entity.Role;
import com.example.workflow_backend.repository.RoleRepository;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initializeRoles(
            RoleRepository roleRepository) {

        return args -> {

            List<String> roles = List.of(
                "ROLE_ADMIN",
                "ROLE_PROJECT_MANAGER",
                "ROLE_DEVELOPER"
            );

            for (String roleName : roles) {

                if (roleRepository.findByName(roleName).isEmpty()) {

                    roleRepository.save(new Role(roleName));

                    System.out.println(
                        "Created role: " + roleName
                    );
                }
            }
        };
    }
}
