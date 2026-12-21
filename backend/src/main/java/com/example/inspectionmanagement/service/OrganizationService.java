package com.example.inspectionmanagement.service;

import com.example.inspectionmanagement.dto.*;
import org.springframework.stereotype.Service;

import java.util.List;


public interface OrganizationService {

    OrganizationResponse create(OrganizationRequest request);

    List<OrganizationResponse> getAll();

    OrganizationResponse getById(Long id);

    OrganizationResponse update(Long id, OrganizationRequest request);

    void deactivate(Long id);
}