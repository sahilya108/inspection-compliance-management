package com.example.inspectionmanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.inspectionmanagement.entity.Asset;
import com.example.inspectionmanagement.enums.AssetStatus;

public interface AssetRepository extends JpaRepository<Asset, Long> {
    boolean existsByAssetCode(String assetCode);
    boolean existsByAssetCodeAndIdNot(String assetCode, Long id);
    List<Asset> findBySiteId(Long siteId);
    List<Asset> findBySiteIdAndActive(Long siteId, boolean active);
    List<Asset> findByStatus(AssetStatus status);
    long countByActive(boolean active);
}
