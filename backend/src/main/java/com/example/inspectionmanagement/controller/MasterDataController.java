
package com.example.inspectionmanagement.controller;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.service.MasterDataService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/master-data")
public class MasterDataController {

    private final MasterDataService service;

    public MasterDataController(MasterDataService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<MasterDataResponse> create(
            @Valid @RequestBody MasterDataRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(request));
    }

    @GetMapping
    public ResponseEntity<List<MasterDataResponse>> getAll(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean active
    ) {
        return ResponseEntity.ok(service.getAll(category, active));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MasterDataResponse> getById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MasterDataResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody MasterDataRequest request
    ) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<MasterDataResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam boolean active
    ) {
        return ResponseEntity.ok(service.updateStatus(id, active));
    }
}
