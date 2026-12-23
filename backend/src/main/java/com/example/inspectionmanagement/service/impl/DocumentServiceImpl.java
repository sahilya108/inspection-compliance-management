package com.example.inspectionmanagement.service.impl;

import com.example.inspectionmanagement.dto.DocumentRequest;
import com.example.inspectionmanagement.dto.DocumentResponse;
import com.example.inspectionmanagement.entity.*;
import com.example.inspectionmanagement.exception.ResourceNotFoundException;
import com.example.inspectionmanagement.repository.*;
import com.example.inspectionmanagement.service.DocumentService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;
    private final InspectionRepository inspectionRepository;
    private final SiteRepository siteRepository;
    private final AssetRepository assetRepository;
    private final CorrectiveActionRepository correctiveActionRepository;
    private final UserRepository userRepository;

    @Value("${app.document.storage:uploads/documents}")
    private String storageLocation;

    public DocumentServiceImpl(
            DocumentRepository documentRepository,
            InspectionRepository inspectionRepository,
            SiteRepository siteRepository,
            AssetRepository assetRepository,
            CorrectiveActionRepository correctiveActionRepository,
            UserRepository userRepository) {

        this.documentRepository = documentRepository;
        this.inspectionRepository = inspectionRepository;
        this.siteRepository = siteRepository;
        this.assetRepository = assetRepository;
        this.correctiveActionRepository = correctiveActionRepository;
        this.userRepository = userRepository;
    }

    @Override
    public DocumentResponse createDocument(
            DocumentRequest request,
            MultipartFile file,
            String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Document document = new Document();

        document.setTitle(request.getTitle().trim());
        document.setDescription(request.getDescription());
        document.setCategory(request.getCategory());
        document.setExternalReference(request.getExternalReference());
        document.setUploadedBy(user);

        if (request.getInspectionId() != null) {
            document.setInspection(
                    inspectionRepository.findById(request.getInspectionId())
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    "Inspection not found")));
        }

        if (request.getSiteId() != null) {
            document.setSite(
                    siteRepository.findById(request.getSiteId())
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    "Site not found")));
        }

        if (request.getAssetId() != null) {
            document.setAsset(
                    assetRepository.findById(request.getAssetId())
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    "Asset not found")));
        }

        if (request.getCorrectiveActionId() != null) {
            document.setCorrectiveAction(
                    correctiveActionRepository.findById(
                                    request.getCorrectiveActionId())
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    "Corrective action not found")));
        }

        // File is optional. Metadata is saved even when no file is provided.
        if (file != null && !file.isEmpty()) {
            validateFile(file);

            try {
                Path directory = Paths.get(storageLocation)
                        .toAbsolutePath().normalize();

                Files.createDirectories(directory);

                String storedName = UUID.randomUUID().toString();

                Path destination = directory.resolve(storedName)
                        .normalize();

                if (!destination.startsWith(directory)) {
                    throw new IllegalArgumentException(
                            "Invalid file path");
                }

                Files.copy(file.getInputStream(), destination,
                        StandardCopyOption.REPLACE_EXISTING);

                document.setOriginalFileName(
                        Paths.get(file.getOriginalFilename())
                                .getFileName().toString());

                document.setStoredFileName(storedName);
                document.setContentType(file.getContentType());
                document.setFileSize(file.getSize());

            } catch (IOException exception) {
                throw new IllegalStateException(
                        "Unable to store uploaded file", exception);
            }
        }

        return mapToResponse(documentRepository.save(document));
    }

    private void validateFile(MultipartFile file) {

        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "File size must not exceed 10 MB");
        }

        String filename = file.getOriginalFilename();

        if (filename == null || filename.isBlank()) {
            throw new IllegalArgumentException("Invalid file name");
        }

        String extension = filename.substring(
                filename.lastIndexOf('.') + 1).toLowerCase();

        if (!List.of("pdf", "jpg", "jpeg", "png").contains(extension)) {
            throw new IllegalArgumentException(
                    "Only PDF, JPG, JPEG and PNG files are allowed");
        }

        if (file.getContentType() == null ||
                !List.of("application/pdf", "image/jpeg", "image/png")
                        .contains(file.getContentType())) {
            throw new IllegalArgumentException(
                    "Unsupported file content type");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> getAllDocuments() {
        return documentRepository.findAll()
                .stream().map(this::mapToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentResponse getDocumentById(Long id) {
        return mapToResponse(findDocument(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> getByInspection(Long id) {
        return documentRepository.findByInspectionId(id)
                .stream().map(this::mapToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> getBySite(Long id) {
        return documentRepository.findBySiteId(id)
                .stream().map(this::mapToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> getByAsset(Long id) {
        return documentRepository.findByAssetId(id)
                .stream().map(this::mapToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> getByCorrectiveAction(Long id) {
        return documentRepository.findByCorrectiveActionId(id)
                .stream().map(this::mapToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] downloadFile(Long id) {
        Document document = findDocument(id);

        if (document.getStoredFileName() == null) {
            throw new IllegalArgumentException(
                    "This document does not have an uploaded file");
        }

        try {
            Path directory = Paths.get(storageLocation)
                    .toAbsolutePath().normalize();

            Path file = directory.resolve(document.getStoredFileName())
                    .normalize();

            if (!file.startsWith(directory) || !Files.exists(file)) {
                throw new ResourceNotFoundException(
                        "Stored file not found");
            }

            return Files.readAllBytes(file);

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to read document file", exception);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public String getDownloadFileName(Long id) {
        Document document = findDocument(id);
        if (document.getStoredFileName() == null) {
            throw new IllegalArgumentException("No file available");
        }
        return document.getOriginalFileName();
    }

    @Override
    @Transactional(readOnly = true)
    public String getDownloadContentType(Long id) {
        Document document = findDocument(id);
        if (document.getStoredFileName() == null) {
            throw new IllegalArgumentException("No file available");
        }
        return document.getContentType() != null
                ? document.getContentType()
                : "application/octet-stream";
    }

    @Override
    public void deleteDocument(Long id) {
        Document document = findDocument(id);

        if (document.getStoredFileName() != null) {
            try {
                Path directory = Paths.get(storageLocation)
                        .toAbsolutePath().normalize();

                Path file = directory.resolve(
                        document.getStoredFileName()).normalize();

                if (file.startsWith(directory)) {
                    Files.deleteIfExists(file);
                }
            } catch (IOException exception) {
                throw new IllegalStateException(
                        "Unable to delete stored file", exception);
            }
        }

        documentRepository.delete(document);
    }

    private Document findDocument(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Document not found"));
    }

    private DocumentResponse mapToResponse(Document document) {

        return new DocumentResponse(
                document.getId(),
                document.getTitle(),
                document.getDescription(),
                document.getCategory(),
                document.getOriginalFileName(),
                document.getContentType(),
                document.getFileSize(),
                document.getInspection() != null
                        ? document.getInspection().getId() : null,
                document.getSite() != null
                        ? document.getSite().getId() : null,
                document.getAsset() != null
                        ? document.getAsset().getId() : null,
                document.getCorrectiveAction() != null
                        ? document.getCorrectiveAction().getId() : null,
                document.getUploadedBy().getId(),
                document.getUploadedBy().getFullName(),
                document.getExternalReference(),
                document.getUploadedAt(),
                document.getStoredFileName() != null
        );
    }
}