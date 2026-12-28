
package com.example.inspectionmanagement.controller;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.service.SystemSettingsService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system-settings")
public class SystemSettingsController {

    private final SystemSettingsService service;

    public SystemSettingsController(SystemSettingsService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<SystemSettingResponse> create(
            @Valid @RequestBody SystemSettingRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(request));
    }

    @GetMapping
    public ResponseEntity<List<SystemSettingResponse>> getAll(
            @RequestParam(required = false) String scope,
            @RequestParam(required = false) Long organizationId
    ) {
        return ResponseEntity.ok(service.getAll(scope, organizationId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SystemSettingResponse> getById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SystemSettingResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody SystemSettingRequest request
    ) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(
            @PathVariable Long id
    ) {
        service.delete(id);
        return ResponseEntity.ok(
                Map.of("message", "Setting deleted successfully")
        );
    }
}
