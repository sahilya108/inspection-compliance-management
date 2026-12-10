package com.example.inspectionmanagement.service.impl;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.entity.Organization;
import com.example.inspectionmanagement.exception.*;
import com.example.inspectionmanagement.repository.OrganizationRepository;
import com.example.inspectionmanagement.service.OrganizationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OrganizationServiceImpl implements OrganizationService {

    private final OrganizationRepository repository;

    public OrganizationServiceImpl(OrganizationRepository repository) {
        this.repository = repository;
    }

    @Override
    public OrganizationResponse create(OrganizationRequest request) {
        if (repository.existsByOrganizationCode(request.organizationCode())) {
            throw new DuplicateResourceException("Organization code already exists");
        }

        Organization organization = new Organization();
        map(request, organization);

        return OrganizationResponse.from(repository.save(organization));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrganizationResponse> getAll() {
        return repository.findAll().stream()
                .map(OrganizationResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrganizationResponse getById(Long id) {
        return OrganizationResponse.from(find(id));
    }

    @Override
    public OrganizationResponse update(Long id, OrganizationRequest request) {
        Organization organization = find(id);

        if (repository.existsByOrganizationCodeAndIdNot(
                request.organizationCode(), id)) {
            throw new DuplicateResourceException("Organization code already exists");
        }

        map(request, organization);
        return OrganizationResponse.from(repository.save(organization));
    }

    @Override
    public void deactivate(Long id) {
        Organization organization = find(id);
        organization.setActive(false);
        repository.save(organization);
    }

    private Organization find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Organization not found: " + id));
    }

    private void map(OrganizationRequest r, Organization o) {
        o.setOrganizationName(r.organizationName());
        o.setOrganizationCode(r.organizationCode());
        o.setEmail(r.email());
        o.setPhone(r.phone());
        o.setAddress(r.address());
        o.setDescription(r.description());
    }
}