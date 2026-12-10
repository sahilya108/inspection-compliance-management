package com.example.inspectionmanagement.service.impl;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.entity.*;
import com.example.inspectionmanagement.enums.AssetStatus;
import com.example.inspectionmanagement.exception.*;
import com.example.inspectionmanagement.repository.*;
import com.example.inspectionmanagement.service.AssetService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AssetServiceImpl implements AssetService {

    private final AssetRepository assetRepository;
    private final SiteRepository siteRepository;

    public AssetServiceImpl(
            AssetRepository assetRepository,
            SiteRepository siteRepository) {
        this.assetRepository = assetRepository;
        this.siteRepository = siteRepository;
    }

    @Override
    public AssetResponse create(AssetRequest request) {
        Site site = findSite(request.siteId());
        validateSite(site);

        if (assetRepository.existsByAssetCode(request.assetCode())) {
            throw new DuplicateResourceException("Asset code already exists");
        }

        Asset asset = new Asset();
        map(request, asset, site);

        return AssetResponse.from(assetRepository.save(asset));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetResponse> getAll() {
        return assetRepository.findAll().stream()
                .map(AssetResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AssetResponse getById(Long id) {
        return AssetResponse.from(findAsset(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetResponse> getBySite(Long siteId) {
        findSite(siteId);

        return assetRepository.findBySiteId(siteId)
                .stream().map(AssetResponse::from).toList();
    }

    @Override
    public AssetResponse update(Long id, AssetRequest request) {
        Asset asset = findAsset(id);
        Site site = findSite(request.siteId());
        validateSite(site);

        if (assetRepository.existsByAssetCodeAndIdNot(request.assetCode(), id)) {
            throw new DuplicateResourceException("Asset code already exists");
        }

        map(request, asset, site);
        return AssetResponse.from(assetRepository.save(asset));
    }

    @Override
    public AssetResponse updateStatus(Long id, AssetStatusRequest request) {
        Asset asset = findAsset(id);
        asset.setStatus(request.status());
        return AssetResponse.from(assetRepository.save(asset));
    }

    @Override
    public void deactivate(Long id) {
        Asset asset = findAsset(id);
        asset.setActive(false);
        assetRepository.save(asset);
    }

    private Asset findAsset(Long id) {
        return assetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Asset not found: " + id));
    }

    private Site findSite(Long id) {
        return siteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Site not found: " + id));
    }

    private void validateSite(Site site) {
        if (!site.isActive()) {
            throw new IllegalArgumentException("Cannot assign asset to inactive site");
        }

        if (!site.getOrganization().isActive()) {
            throw new IllegalArgumentException("Cannot assign asset to inactive organization");
        }
    }

    private void map(AssetRequest r, Asset a, Site s) {
        a.setAssetName(r.assetName());
        a.setAssetCode(r.assetCode());
        a.setCategory(r.category());
        a.setDescription(r.description());
        a.setSerialNumber(r.serialNumber());
        a.setManufacturer(r.manufacturer());
        a.setModelNumber(r.modelNumber());
        a.setSite(s);
        a.setPurchaseDate(r.purchaseDate());
        a.setInstallationDate(r.installationDate());
        a.setWarrantyExpiryDate(r.warrantyExpiryDate());
        a.setStatus(r.status() == null ? AssetStatus.OPERATIONAL : r.status());
    }
}