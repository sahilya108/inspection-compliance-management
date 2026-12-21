package com.example.inspectionmanagement.service.impl;

import com.example.inspectionmanagement.dto.OrganizationRequest;
import com.example.inspectionmanagement.dto.OrganizationResponse;
import com.example.inspectionmanagement.entity.Organization;
import com.example.inspectionmanagement.exception.DuplicateResourceException;
import com.example.inspectionmanagement.exception.ResourceNotFoundException;
import com.example.inspectionmanagement.repository.OrganizationRepository;
import com.example.inspectionmanagement.service.OrganizationService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OrganizationServiceImpl implements OrganizationService {

    private final OrganizationRepository organizationRepository;

    public OrganizationServiceImpl(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }

    @Override
    public OrganizationResponse create(OrganizationRequest request) {

        if (organizationRepository.existsByOrganizationCode(
                request.organizationCode())) {
            throw new DuplicateResourceException(
                    "Organization code already exists");
        }

        Organization organization = new Organization();

        map(request, organization);

        organization.setActive(true);

        return OrganizationResponse.from(
                organizationRepository.save(organization));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrganizationResponse> getAll() {

        return organizationRepository.findAll()
                .stream()
                .map(OrganizationResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrganizationResponse getById(Long id) {

        return OrganizationResponse.from(findOrganization(id));
    }

    @Override
    public OrganizationResponse update(Long id, OrganizationRequest request) {

        Organization organization = findOrganization(id);

        if (organizationRepository.existsByOrganizationCodeAndIdNot(
                request.organizationCode(), id)) {
            throw new DuplicateResourceException(
                    "Organization code already exists");
        }

        map(request, organization);

        return OrganizationResponse.from(
                organizationRepository.save(organization));
    }

    @Override
    public void deactivate(Long id) {

        Organization organization = findOrganization(id);

        organization.setActive(false);

        organizationRepository.save(organization);
    }

    private Organization findOrganization(Long id) {

        return organizationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Organization not found: " + id));
    }

    private void map(OrganizationRequest request, Organization organization) {

        organization.setOrganizationName(request.organizationName());
        organization.setOrganizationCode(request.organizationCode());
        organization.setEmail(request.email());
        organization.setPhone(request.phone());
        organization.setAddress(request.address());
        organization.setDescription(request.description());
    }
}