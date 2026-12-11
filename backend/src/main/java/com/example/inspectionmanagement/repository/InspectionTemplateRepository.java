package com.example.inspectionmanagement.repository;

import com.example.inspectionmanagement.entity.InspectionTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InspectionTemplateRepository
        extends JpaRepository<InspectionTemplate, Long> {

    boolean existsByTemplateCode(String templateCode);

    boolean existsByTemplateCodeAndIdNot(String templateCode, Long id);

    List<InspectionTemplate> findByActive(boolean active);
}