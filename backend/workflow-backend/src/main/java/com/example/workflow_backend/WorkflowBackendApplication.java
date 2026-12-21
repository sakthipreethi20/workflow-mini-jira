package com.example.workflow_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(
	    excludeName = "org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration"
	)public class WorkflowBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(WorkflowBackendApplication.class, args);
	}

}
