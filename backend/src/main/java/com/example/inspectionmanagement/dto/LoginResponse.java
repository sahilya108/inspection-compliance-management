
package com.example.inspectionmanagement.dto;

public record LoginResponse(
        String token,
        String tokenType,
        long expiresIn
) {}
