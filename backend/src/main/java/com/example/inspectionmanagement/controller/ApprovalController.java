package com.example.inspectionmanagement.controller;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.service.ApprovalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {

    private final ApprovalService service;

    public ApprovalController(ApprovalService service) {
        this.service = service;
    }

    @PostMapping("/submit")
    public ResponseEntity<ApprovalResponse> submit(
            @Valid @RequestBody ApprovalSubmitRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.submit(request));
    }

    @GetMapping("/pending")
    public ResponseEntity<List<ApprovalResponse>> getPending() {
        return ResponseEntity.ok(service.getPending());
    }

    @GetMapping("/my-submissions")
    public ResponseEntity<List<ApprovalResponse>> getMySubmissions() {
        return ResponseEntity.ok(service.getMySubmissions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApprovalResponse> getById(
            @PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PatchMapping("/{id}/approve")
    public ResponseEntity<ApprovalResponse> approve(
            @PathVariable Long id,
            @Valid @RequestBody ApprovalDecisionRequest request) {

        return ResponseEntity.ok(service.approve(id, request));
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<ApprovalResponse> reject(
            @PathVariable Long id,
            @Valid @RequestBody ApprovalDecisionRequest request) {

        return ResponseEntity.ok(service.reject(id, request));
    }

    @PostMapping("/{id}/resubmit")
    public ResponseEntity<ApprovalResponse> resubmit(
            @PathVariable Long id,
            @Valid @RequestBody ApprovalSubmitRequest request) {

        return ResponseEntity.ok(service.resubmit(id, request));
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<ApprovalHistoryResponse>> getHistory(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.getHistory(id));
    }
}