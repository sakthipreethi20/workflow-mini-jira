
package com.example.workflow_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.example.workflow_backend.security.JwtAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

    	http
        .csrf(csrf -> csrf.disable())

        .sessionManagement(session ->
            session.sessionCreationPolicy(
                SessionCreationPolicy.STATELESS
            )
        )

        .exceptionHandling(exception -> exception
        	    .authenticationEntryPoint((request, response, ex) -> {
        	        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        	    })
        	    .accessDeniedHandler((request, response, ex) -> {
        	        response.setStatus(HttpStatus.FORBIDDEN.value());
        	    })
        	)

        .authorizeHttpRequests(auth -> auth
        		.requestMatchers(
        			    "/api/users/register",
        			    "/api/users/login",
        			    "/api/health"
        			).permitAll()

        			.requestMatchers("/api/admin/**").hasRole("ADMIN")
        			.requestMatchers("/api/project-manager/**").hasRole("PROJECT_MANAGER")
        			.requestMatchers("/api/developer/**").hasRole("DEVELOPER")

        			.anyRequest().authenticated()
        )

        .addFilterBefore(
            jwtAuthenticationFilter,
            UsernamePasswordAuthenticationFilter.class
        );
        return http.build();
    }
}
