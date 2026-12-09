
package com.example.inspectionmanagement.service;

import com.example.inspectionmanagement.dto.LoginRequest;
import com.example.inspectionmanagement.dto.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
}
