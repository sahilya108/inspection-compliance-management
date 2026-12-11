package com.example.inspectionmanagement.service;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.enums.CorrectiveActionStatus;
import java.util.List;

public interface CorrectiveActionService {
    CorrectiveActionResponse create(CorrectiveActionRequest request);
    List<CorrectiveActionResponse> getAll();
    List<CorrectiveActionResponse> getByInspection(Long inspectionId);
    CorrectiveActionResponse updateStatus(Long id, CorrectiveActionStatus status);
}