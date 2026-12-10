package com.example.inspectionmanagement.repository;

import com.example.inspectionmanagement.entity.Site;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SiteRepository extends JpaRepository<Site, Long> {

    boolean existsByOrganizationIdAndSiteCode(
            Long organizationId, String siteCode);

    boolean existsByOrganizationIdAndSiteCodeAndIdNot(
            Long organizationId, String siteCode, Long id);

    List<Site> findByOrganizationId(Long organizationId);

    List<Site> findByOrganizationIdAndActive(
            Long organizationId, boolean active);
}