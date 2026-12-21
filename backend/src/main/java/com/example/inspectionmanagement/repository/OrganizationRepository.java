package com.example.inspectionmanagement.repository;

import com.example.inspectionmanagement.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrganizationRepository extends JpaRepository<Organization, Long> {
    boolean existsByOrganizationCode(String organizationCode);
    boolean existsByOrganizationCodeAndIdNot(String organizationCode, Long id);
    List<Organization> findByActive(boolean active);
    long countByActive(boolean active);
}
