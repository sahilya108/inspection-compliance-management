package com.example.inspectionmanagement.repository;

import com.example.inspectionmanagement.entity.Asset;
import com.example.inspectionmanagement.enums.AssetStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AssetRepository extends JpaRepository<Asset, Long> {
    boolean existsByAssetCode(String assetCode);
    boolean existsByAssetCodeAndIdNot(String assetCode, Long id);
    List<Asset> findBySiteId(Long siteId);
    List<Asset> findBySiteIdAndActive(Long siteId, boolean active);
    List<Asset> findByStatus(AssetStatus status);
    long countByActive(boolean active);
}
