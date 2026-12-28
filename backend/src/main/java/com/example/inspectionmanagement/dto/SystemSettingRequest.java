
package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.enums.SettingScope;
import com.example.inspectionmanagement.enums.SettingValueType;
import jakarta.validation.constraints.*;

public record SystemSettingRequest(

        @NotNull
        SettingScope scope,

        Long organizationId,

        @NotBlank
        @Pattern(regexp = "[A-Z][A-Z0-9_]{1,99}")
        String settingKey,

        @NotBlank
        @Size(max = 2000)
        String settingValue,

        @NotNull
        SettingValueType valueType,

        @Size(max = 500)
        String description

) {}
