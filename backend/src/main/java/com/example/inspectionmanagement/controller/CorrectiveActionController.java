package com.example.inspectionmanagement.controller;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.enums.CorrectiveActionStatus;
import com.example.inspectionmanagement.service.CorrectiveActionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/corrective-actions")
public class CorrectiveActionController {

    private final CorrectiveActionService service;

    public CorrectiveActionController(CorrectiveActionService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CorrectiveActionResponse> create(
            @Valid @RequestBody CorrectiveActionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public ResponseEntity<List<CorrectiveActionResponse>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/by-inspection/{inspectionId}")
    public ResponseEntity<List<CorrectiveActionResponse>> getByInspection(
            @PathVariable Long inspectionId) {
        return ResponseEntity.ok(service.getByInspection(inspectionId));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<CorrectiveActionResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam CorrectiveActionStatus status) {
        return ResponseEntity.ok(service.updateStatus(id, status));
    }
}