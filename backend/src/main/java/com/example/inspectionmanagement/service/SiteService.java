package com.example.inspectionmanagement.service;

import com.example.inspectionmanagement.dto.*;
import java.util.List;

public interface SiteService {

    SiteResponse create(SiteRequest request);

    List<SiteResponse> getAll();

    SiteResponse getById(Long id);

    List<SiteResponse> getByOrganization(Long organizationId);

    SiteResponse update(Long id, SiteRequest request);

    void deactivate(Long id);
}