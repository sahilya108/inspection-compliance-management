package com.example.inspectionmanagement.controller;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.service.InspectionTemplateService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inspection-templates")
public class InspectionTemplateController {

    private final InspectionTemplateService service;

    public InspectionTemplateController(InspectionTemplateService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<InspectionTemplateResponse> create(
            @Valid @RequestBody InspectionTemplateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public ResponseEntity<List<InspectionTemplateResponse>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<InspectionTemplateResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InspectionTemplateResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody InspectionTemplateRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Map<String, String>> deactivate(@PathVariable Long id) {
        service.deactivate(id);
        return ResponseEntity.ok(Map.of("message", "Template deactivated successfully"));
    }

    @PostMapping("/questions")
    public ResponseEntity<TemplateQuestionResponse> addQuestion(
            @Valid @RequestBody TemplateQuestionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.addQuestion(request));
    }

    @GetMapping("/{id}/questions")
    public ResponseEntity<List<TemplateQuestionResponse>> getQuestions(
            @PathVariable Long id) {
        return ResponseEntity.ok(service.getQuestions(id));
    }
}