package com.example.inspectionmanagement.service;

import com.example.inspectionmanagement.dto.*;
import java.util.List;

public interface AssetService {

    AssetResponse create(AssetRequest request);

    List<AssetResponse> getAll();

    AssetResponse getById(Long id);

    List<AssetResponse> getBySite(Long siteId);

    AssetResponse update(Long id, AssetRequest request);

    AssetResponse updateStatus(Long id, AssetStatusRequest request);

    void deactivate(Long id);
}