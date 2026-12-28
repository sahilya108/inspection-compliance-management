package com.example.inspectionmanagement.service.impl;

import com.example.inspectionmanagement.dto.LoginRequest;
import com.example.inspectionmanagement.dto.LoginResponse;
import com.example.inspectionmanagement.entity.User;
import com.example.inspectionmanagement.repository.UserRepository;
import com.example.inspectionmanagement.security.JwtService;
import com.example.inspectionmanagement.security.LoginRateLimiter;
import com.example.inspectionmanagement.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final LoginRateLimiter rateLimiter;

    public AuthServiceImpl(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            JwtService jwtService,
            LoginRateLimiter rateLimiter) {

        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.rateLimiter = rateLimiter;
    }

    @Override
    public LoginResponse login(LoginRequest request) {

        String email = request.email().trim().toLowerCase();

        if (rateLimiter.isBlocked(email)) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Too many login attempts. Try again after 15 minutes.");
        }

        try {

            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            email, request.password()));

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() ->
                            new BadCredentialsException("Invalid credentials"));

            rateLimiter.reset(email);

            return new LoginResponse(
                    jwtService.generateToken(user),
                    "Bearer",
                    jwtService.getExpiration() / 1000
            );

        } catch (BadCredentialsException ex) {

            rateLimiter.recordFailure(email);

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password");
        }
    }
}