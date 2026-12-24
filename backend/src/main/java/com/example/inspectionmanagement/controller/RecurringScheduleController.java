package com.example.inspectionmanagement.controller;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.service.RecurringScheduleService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recurring-schedules")
public class RecurringScheduleController {

    private final RecurringScheduleService service;

    public RecurringScheduleController(
            RecurringScheduleService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<RecurringScheduleResponse> create(
            @Valid @RequestBody RecurringScheduleRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(request));
    }

    @GetMapping
    public ResponseEntity<List<RecurringScheduleResponse>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecurringScheduleResponse> getById(
            @PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<RecurringScheduleResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody RecurringScheduleStatusRequest request) {

        return ResponseEntity.ok(service.updateStatus(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}