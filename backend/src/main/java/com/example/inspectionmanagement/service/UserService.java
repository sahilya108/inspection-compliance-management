
package com.example.inspectionmanagement.service;

import com.example.inspectionmanagement.dto.*;
import java.util.List;

public interface UserService {
    UserResponse createUser(CreateUserRequest request);
    List<UserResponse> getAllUsers();
    UserResponse getUserById(Long id);
    UserResponse updateUser(Long id, UpdateUserRequest request);
    void deactivateUser(Long id);
    void changePassword(String email, ChangePasswordRequest request);
}
