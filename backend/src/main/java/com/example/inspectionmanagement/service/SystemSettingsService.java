
package com.example.inspectionmanagement.service;

import com.example.inspectionmanagement.dto.*;
import java.util.List;

public interface SystemSettingsService {

    SystemSettingResponse create(SystemSettingRequest request);

    List<SystemSettingResponse> getAll(
            String scope, Long organizationId
    );

    SystemSettingResponse getById(Long id);

    SystemSettingResponse update(
            Long id, SystemSettingRequest request
    );

    void delete(Long id);
}
