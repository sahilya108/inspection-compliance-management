
package com.example.inspectionmanagement.service.impl;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.entity.*;
import com.example.inspectionmanagement.enums.*;
import com.example.inspectionmanagement.exception.*;
import com.example.inspectionmanagement.repository.*;
import com.example.inspectionmanagement.service.SystemSettingsService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class SystemSettingsServiceImpl
        implements SystemSettingsService {

    private final SystemSettingRepository repository;
    private final OrganizationRepository organizationRepository;

    public SystemSettingsServiceImpl(
            SystemSettingRepository repository,
            OrganizationRepository organizationRepository
    ) {
        this.repository = repository;
        this.organizationRepository = organizationRepository;
    }

    private String scopeKey(SettingScope scope, Long organizationId) {
        if (scope == SettingScope.GLOBAL) {
            if (organizationId != null) {
                throw new IllegalArgumentException(
                        "Global settings cannot have organizationId"
                );
            }
            return "GLOBAL";
        }

        if (organizationId == null) {
            throw new IllegalArgumentException(
                    "organizationId is required for organization settings"
            );
        }

        organizationRepository.findById(organizationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Organization not found"));

        return "ORG:" + organizationId;
    }

    private void validateValue(
            SettingValueType type, String value
    ) {
        try {
            switch (type) {
                case BOOLEAN -> {
                    if (!value.equalsIgnoreCase("true")
                            && !value.equalsIgnoreCase("false")) {
                        throw new IllegalArgumentException(
                                "Boolean setting must be true or false"
                        );
                    }
                }
                case NUMBER -> new BigDecimal(value);
                case STRING -> { }
            }
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Invalid numeric setting value"
            );
        }
    }

    private SystemSettingResponse map(SystemSetting setting) {
        return SystemSettingResponse.from(setting);
    }

    @Override
    public SystemSettingResponse create(SystemSettingRequest request) {
        String key = scopeKey(
                request.scope(), request.organizationId()
        );

        validateValue(request.valueType(), request.settingValue());

        if (repository.findByScopeKeyAndSettingKey(
                key, request.settingKey()).isPresent()) {
            throw new DuplicateResourceException(
                    "Setting key already exists in this scope"
            );
        }

        SystemSetting setting = new SystemSetting();
        setting.setScope(request.scope());
        setting.setScopeKey(key);
        setting.setSettingKey(request.settingKey());
        setting.setSettingValue(request.settingValue());
        setting.setValueType(request.valueType());
        setting.setDescription(request.description());

        if (request.scope() == SettingScope.ORGANIZATION) {
            setting.setOrganization(
                    organizationRepository.findById(request.organizationId())
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Organization not found"
                                    ))
            );
        }

        return map(repository.save(setting));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SystemSettingResponse> getAll(
            String scope, Long organizationId
    ) {
        SettingScope selectedScope = scope == null
                ? SettingScope.GLOBAL
                : SettingScope.valueOf(scope.toUpperCase());

        String key = scopeKey(selectedScope, organizationId);

        return repository.findByScopeKey(key)
                .stream().map(this::map).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SystemSettingResponse getById(Long id) {
        return map(repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Setting not found")));
    }

    @Override
    public SystemSettingResponse update(
            Long id, SystemSettingRequest request
    ) {
        SystemSetting setting = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Setting not found"));

        String key = scopeKey(
                request.scope(), request.organizationId()
        );

        validateValue(request.valueType(), request.settingValue());

        if (repository.existsByScopeKeyAndSettingKeyAndIdNot(
                key, request.settingKey(), id)) {
            throw new DuplicateResourceException(
                    "Setting key already exists in this scope"
            );
        }

        setting.setScope(request.scope());
        setting.setScopeKey(key);
        setting.setSettingKey(request.settingKey());
        setting.setSettingValue(request.settingValue());
        setting.setValueType(request.valueType());
        setting.setDescription(request.description());

        if (request.scope() == SettingScope.ORGANIZATION) {
            setting.setOrganization(
                    organizationRepository.findById(request.organizationId())
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Organization not found"
                                    ))
            );
        } else {
            setting.setOrganization(null);
        }

        return map(repository.save(setting));
    }

    @Override
    public void delete(Long id) {
        SystemSetting setting = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Setting not found"));

        repository.delete(setting);
    }
}
