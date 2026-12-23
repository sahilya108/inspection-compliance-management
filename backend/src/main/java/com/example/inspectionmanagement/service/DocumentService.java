package com.example.inspectionmanagement.service;

import com.example.inspectionmanagement.dto.DocumentRequest;
import com.example.inspectionmanagement.dto.DocumentResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DocumentService {

    DocumentResponse createDocument(
            DocumentRequest request,
            MultipartFile file,
            String userEmail
    );

    List<DocumentResponse> getAllDocuments();

    DocumentResponse getDocumentById(Long id);

    List<DocumentResponse> getByInspection(Long inspectionId);

    List<DocumentResponse> getBySite(Long siteId);

    List<DocumentResponse> getByAsset(Long assetId);

    List<DocumentResponse> getByCorrectiveAction(Long actionId);

    byte[] downloadFile(Long id);

    String getDownloadFileName(Long id);

    String getDownloadContentType(Long id);

    void deleteDocument(Long id);
}