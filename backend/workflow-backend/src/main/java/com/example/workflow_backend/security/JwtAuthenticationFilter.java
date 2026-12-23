
package com.example.workflow_backend.security;

import java.io.IOException;
import java.util.Collection;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.workflow_backend.repository.UserRepository;
import com.example.workflow_backend.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserRepository userRepository) {

        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        final String authorizationHeader =
                request.getHeader("Authorization");

        if (authorizationHeader == null
                || !authorizationHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        final String token = authorizationHeader.substring(7);

        try {
            String email = jwtService.extractUsername(token);
            System.out.println("JWT subject email: " + email);
            System.out.println("JWT token valid: " + jwtService.isTokenValid(token, email));
            System.out.println("User found: " + userRepository.findByEmail(email).isPresent());
            System.out.println("User active: " + userRepository.findByEmail(email)
                    .map(user -> user.isActive()).orElse(false));

            if (email != null
                    && SecurityContextHolder.getContext().getAuthentication() == null
                    && jwtService.isTokenValid(token, email)) {

            	userRepository.findByEmail(email)
                .filter(user -> user.isActive())
                .ifPresent(user -> {

                    Collection<? extends GrantedAuthority> authorities =
                            user.getRoles().stream()
                                    .map(role -> new SimpleGrantedAuthority(role.getName()))
                                    .toList();

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    email,
                                    null,
                                    authorities
                            );

                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);
                });
            }

        } catch (io.jsonwebtoken.JwtException
                | IllegalArgumentException ex) {

            SecurityContextHolder.clearContext();
            
        }
       

        filterChain.doFilter(request, response);
    }
}
