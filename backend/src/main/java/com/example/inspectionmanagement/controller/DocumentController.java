package com.example.inspectionmanagement.controller;

import com.example.inspectionmanagement.dto.DocumentRequest;
import com.example.inspectionmanagement.dto.DocumentResponse;
import com.example.inspectionmanagement.service.DocumentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import tools.jackson.databind.ObjectMapper;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;
    private final ObjectMapper objectMapper;

    public DocumentController(
            DocumentService documentService,
            ObjectMapper objectMapper) {
        this.documentService = documentService;
        this.objectMapper = objectMapper;
    }

    // Create metadata-only document record.
    @PostMapping
    public ResponseEntity<DocumentResponse> createDocument(
            @Valid @RequestBody DocumentRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                documentService.createDocument(
                        request, null, authentication.getName()));
    }

    // Create document with optional uploaded file.
    @PostMapping(value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentResponse> uploadDocument(
            @RequestPart("document") String documentJson,
            @RequestPart(value = "file", required = false)
            MultipartFile file,
            Authentication authentication) {

        DocumentRequest request = objectMapper.readValue(
                documentJson, DocumentRequest.class);

        return ResponseEntity.ok(
                documentService.createDocument(
                        request, file, authentication.getName()));
    }

    @GetMapping
    public ResponseEntity<List<DocumentResponse>> getAllDocuments() {
        return ResponseEntity.ok(documentService.getAllDocuments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentResponse> getDocument(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                documentService.getDocumentById(id));
    }

    @GetMapping("/inspection/{inspectionId}")
    public ResponseEntity<List<DocumentResponse>> getByInspection(
            @PathVariable Long inspectionId) {
        return ResponseEntity.ok(
                documentService.getByInspection(inspectionId));
    }

    @GetMapping("/site/{siteId}")
    public ResponseEntity<List<DocumentResponse>> getBySite(
            @PathVariable Long siteId) {
        return ResponseEntity.ok(documentService.getBySite(siteId));
    }

    @GetMapping("/asset/{assetId}")
    public ResponseEntity<List<DocumentResponse>> getByAsset(
            @PathVariable Long assetId) {
        return ResponseEntity.ok(documentService.getByAsset(assetId));
    }

    @GetMapping("/corrective-action/{actionId}")
    public ResponseEntity<List<DocumentResponse>> getByCorrectiveAction(
            @PathVariable Long actionId) {
        return ResponseEntity.ok(
                documentService.getByCorrectiveAction(actionId));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadFile(
            @PathVariable Long id) {

        byte[] content = documentService.downloadFile(id);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        documentService.getDownloadContentType(id)))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" +
                                documentService.getDownloadFileName(id) +
                                "\"")
                .body(content);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(
            @PathVariable Long id) {
        documentService.deleteDocument(id);
        return ResponseEntity.noContent().build();
    }
}