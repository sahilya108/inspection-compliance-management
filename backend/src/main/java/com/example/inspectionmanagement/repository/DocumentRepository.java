package com.example.inspectionmanagement.repository;

import com.example.inspectionmanagement.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentRepository
        extends JpaRepository<Document, Long> {

    List<Document> findByInspectionId(Long inspectionId);

    List<Document> findBySiteId(Long siteId);

    List<Document> findByAssetId(Long assetId);

    List<Document> findByCorrectiveActionId(Long correctiveActionId);
}