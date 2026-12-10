package com.example.inspectionmanagement.service.impl;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.entity.*;
import com.example.inspectionmanagement.exception.*;
import com.example.inspectionmanagement.repository.*;
import com.example.inspectionmanagement.service.SiteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SiteServiceImpl implements SiteService {

    private final SiteRepository siteRepository;
    private final OrganizationRepository organizationRepository;

    public SiteServiceImpl(
            SiteRepository siteRepository,
            OrganizationRepository organizationRepository) {
        this.siteRepository = siteRepository;
        this.organizationRepository = organizationRepository;
    }

    @Override
    public SiteResponse create(SiteRequest request) {
        Organization organization = findOrganization(request.organizationId());

        if (!organization.isActive()) {
            throw new IllegalArgumentException("Cannot create site under inactive organization");
        }

        if (siteRepository.existsByOrganizationIdAndSiteCode(
                request.organizationId(), request.siteCode())) {
            throw new DuplicateResourceException("Site code already exists in this organization");
        }

        Site site = new Site();
        map(request, site, organization);

        return SiteResponse.from(siteRepository.save(site));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SiteResponse> getAll() {
        return siteRepository.findAll().stream()
                .map(SiteResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SiteResponse getById(Long id) {
        return SiteResponse.from(findSite(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SiteResponse> getByOrganization(Long organizationId) {
        findOrganization(organizationId);

        return siteRepository.findByOrganizationId(organizationId)
                .stream().map(SiteResponse::from).toList();
    }

    @Override
    public SiteResponse update(Long id, SiteRequest request) {
        Site site = findSite(id);
        Organization organization = findOrganization(request.organizationId());

        if (!organization.isActive()) {
            throw new IllegalArgumentException("Cannot assign site to inactive organization");
        }

        if (siteRepository.existsByOrganizationIdAndSiteCodeAndIdNot(
                request.organizationId(), request.siteCode(), id)) {
            throw new DuplicateResourceException("Site code already exists in this organization");
        }

        map(request, site, organization);
        return SiteResponse.from(siteRepository.save(site));
    }

    @Override
    public void deactivate(Long id) {
        Site site = findSite(id);
        site.setActive(false);
        siteRepository.save(site);
    }

    private Site findSite(Long id) {
        return siteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Site not found: " + id));
    }

    private Organization findOrganization(Long id) {
        return organizationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + id));
    }

    private void map(SiteRequest r, Site s, Organization o) {
        s.setSiteName(r.siteName());
        s.setSiteCode(r.siteCode());
        s.setOrganization(o);
        s.setAddress(r.address());
        s.setCity(r.city());
        s.setState(r.state());
        s.setCountry(r.country());
        s.setPostalCode(r.postalCode());
        s.setSiteManagerName(r.siteManagerName());
        s.setContactNumber(r.contactNumber());
    }
}