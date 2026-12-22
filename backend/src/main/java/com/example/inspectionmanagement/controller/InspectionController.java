package com.example.inspectionmanagement.controller;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.service.InspectionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inspections")
public class InspectionController {

    private final InspectionService service;

    
    public InspectionController(InspectionService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<InspectionResponse> create(
            @Valid @RequestBody InspectionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public ResponseEntity<List<InspectionResponse>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<InspectionResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping("/by-site/{siteId}")
    public ResponseEntity<List<InspectionResponse>> getBySite(
            @PathVariable Long siteId) {
        return ResponseEntity.ok(service.getBySite(siteId));
    }

    @PatchMapping("/{id}/start")
    public ResponseEntity<InspectionResponse> start(@PathVariable Long id) {
        return ResponseEntity.ok(service.start(id));
    }

    @PostMapping("/{id}/results")
    public ResponseEntity<InspectionResultResponse> submitResult(
            @PathVariable Long id,
            @Valid @RequestBody InspectionResultRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.submitResult(id, request));
    }

    @GetMapping("/{id}/results")
    public ResponseEntity<List<InspectionResultResponse>> getResults(
            @PathVariable Long id) {
        return ResponseEntity.ok(service.getResults(id));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<InspectionResponse> complete(@PathVariable Long id) {
        return ResponseEntity.ok(service.complete(id));
    }

    // Manager reassigns an inspection
    @PatchMapping("/{id}/assignment")
    public ResponseEntity<InspectionResponse> reassign(
            @PathVariable Long id,
            @Valid @RequestBody AssignmentRequest request) {

        return ResponseEntity.ok(service.reassign(id, request));
    }

    // Inspector accepts assignment
    @PatchMapping("/{id}/assignment/accept")
    public ResponseEntity<InspectionResponse> acceptAssignment(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.acceptAssignment(id));
    }

    // Inspector rejects assignment
    @PatchMapping("/{id}/assignment/reject")
    public ResponseEntity<InspectionResponse> rejectAssignment(
            @PathVariable Long id,
            @Valid @RequestBody AssignmentDecisionRequest request) {

        return ResponseEntity.ok(
                service.rejectAssignment(id, request));
    }

    // Inspector views own assignments
    @GetMapping("/my-assignments")
    public ResponseEntity<List<InspectionResponse>> getMyAssignments() {

        return ResponseEntity.ok(service.getMyAssignments());
    }

    // Manager views overdue inspections
    @GetMapping("/overdue")
    public ResponseEntity<List<InspectionResponse>> getOverdueInspections() {

        return ResponseEntity.ok(service.getOverdueInspections());
    }
}