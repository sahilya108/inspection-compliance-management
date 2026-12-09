
package com.example.inspectionmanagement.service.impl;

import com.example.inspectionmanagement.dto.LoginRequest;
import com.example.inspectionmanagement.dto.LoginResponse;
import com.example.inspectionmanagement.entity.User;
import com.example.inspectionmanagement.repository.UserRepository;
import com.example.inspectionmanagement.security.JwtService;
import com.example.inspectionmanagement.service.AuthService;
import org.springframework.security.authentication.*;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public AuthServiceImpl(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @Override
    public LoginResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(), request.password()));

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() ->
                        new BadCredentialsException("Invalid credentials"));

        return new LoginResponse(
                jwtService.generateToken(user),
                "Bearer",
                jwtService.getExpiration() / 1000
        );
    }
}
