package com.example.inspectionmanagement.audit;

import com.example.inspectionmanagement.entity.AuditLog;
import com.example.inspectionmanagement.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuditLogInterceptor implements HandlerInterceptor {

    private final AuditLogService auditLogService;

    public AuditLogInterceptor(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @Override
    public void afterCompletion(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler,
            Exception exception
    ) {

        String method = request.getMethod();
        String endpoint = request.getRequestURI();

        boolean loginRequest =
                endpoint.equals("/api/auth/login")
                        && method.equals("POST");

        boolean writeRequest =
                method.equals("POST")
                        || method.equals("PUT")
                        || method.equals("PATCH")
                        || method.equals("DELETE");

        if (!loginRequest && !writeRequest) {
            return;
        }

        try {
            Authentication authentication =
                    SecurityContextHolder.getContext()
                            .getAuthentication();

            String actorEmail = "UNKNOWN";

            if (authentication != null
                    && authentication.isAuthenticated()
                    && authentication.getName() != null
                    && !authentication.getName().equals("anonymousUser")) {
                actorEmail = authentication.getName();
            }

            AuditLog log = new AuditLog();

            log.setActorEmail(actorEmail);
            log.setHttpMethod(method);
            log.setEndpoint(endpoint);
            log.setStatusCode(response.getStatus());
            log.setIpAddress(request.getRemoteAddr());

            String module = getModule(endpoint);
            log.setModule(module);

            log.setAction(getAction(method, endpoint));

            auditLogService.record(log);

        } catch (Exception ignored) {
            // Audit persistence failure must not break the API response.
            // Configure operational alerts for audit storage failures.
        }
    }

    private String getModule(String endpoint) {

        String[] parts = endpoint.split("/");

        if (parts.length < 3) {
            return "SYSTEM";
        }

        String module = parts[2];

        return module.toUpperCase();
    }

    private String getAction(String method, String endpoint) {

        if (endpoint.equals("/api/auth/login")) {
            return "LOGIN_ATTEMPT";
        }

        return switch (method) {
            case "POST" -> "CREATE";
            case "PUT" -> "UPDATE";
            case "PATCH" -> "MODIFY";
            case "DELETE" -> "DELETE";
            default -> "UNKNOWN";
        };
    }
}