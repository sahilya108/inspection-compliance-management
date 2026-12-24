package com.example.inspectionmanagement.service;

import com.example.inspectionmanagement.dto.*;
import java.util.List;

public interface ApprovalService {

    ApprovalResponse submit(ApprovalSubmitRequest request);

    List<ApprovalResponse> getPending();

    List<ApprovalResponse> getMySubmissions();

    ApprovalResponse getById(Long id);

    ApprovalResponse approve(Long id, ApprovalDecisionRequest request);

    ApprovalResponse reject(Long id, ApprovalDecisionRequest request);

    ApprovalResponse resubmit(Long id, ApprovalSubmitRequest request);

    List<ApprovalHistoryResponse> getHistory(Long id);
}