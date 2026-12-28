
package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.entity.SystemSetting;

import java.time.LocalDateTime;

public record SystemSettingResponse(
        Long id,
        String scope,
        Long organizationId,
        String settingKey,
        String settingValue,
        String valueType,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static SystemSettingResponse from(SystemSetting s) {
        return new SystemSettingResponse(
                s.getId(),
                s.getScope().name(),
                s.getOrganization() == null
                        ? null : s.getOrganization().getId(),
                s.getSettingKey(),
                s.getSettingValue(),
                s.getValueType().name(),
                s.getDescription(),
                s.getCreatedAt(),
                s.getUpdatedAt()
        );
    }
}
