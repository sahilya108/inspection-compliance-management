package com.example.inspectionmanagement.service;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.entity.User;
import com.example.inspectionmanagement.enums.Role;
import com.example.inspectionmanagement.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserResponse createUser(CreateUserRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email already registered");
        }

        User user = new User();
        user.setFullName(request.fullName());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setActive(true);

        return UserResponse.from(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return UserResponse.from(findUser(id));
    }

    @Override
    public UserResponse updateUser(
            Long id,
            UpdateUserRequest request) {

        User user = findUser(id);

        userRepository.findByEmail(request.email())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Email already registered");
                });

        boolean securityChanged =
                !user.getEmail().equals(request.email())
                        || user.getRole() != request.role();

        if (user.getRole() == Role.SYSTEM_ADMIN
                && request.role() != Role.SYSTEM_ADMIN
                && user.isActive()
                && userRepository.countByRoleAndActiveTrue(
                Role.SYSTEM_ADMIN) <= 1) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot change the role of the last active System Admin");
        }

        user.setFullName(request.fullName());
        user.setEmail(request.email());
        user.setRole(request.role());

        if (securityChanged) {
            user.setTokenVersion(user.getTokenVersion() + 1);
        }

        return UserResponse.from(userRepository.save(user));
    }

    @Override
    public void deactivateUser(Long id) {

        User user = findUser(id);

        if (user.getRole() == Role.SYSTEM_ADMIN
                && user.isActive()
                && userRepository.countByRoleAndActiveTrue(
                Role.SYSTEM_ADMIN) <= 1) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot deactivate the last active System Admin");
        }

        user.setActive(false);
        user.setTokenVersion(user.getTokenVersion() + 1);

        userRepository.save(user);
    }

    @Override
    public void changePassword(
            String email,
            ChangePasswordRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        if (!passwordEncoder.matches(
                request.currentPassword(), user.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Current password is incorrect");
        }

        if (passwordEncoder.matches(
                request.newPassword(), user.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "New password must be different from current password");
        }

        user.setPassword(passwordEncoder.encode(request.newPassword()));
        user.setTokenVersion(user.getTokenVersion() + 1);

        userRepository.save(user);
    }

    private User findUser(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }
}