package com.example.inspectionmanagement.service;

import com.example.inspectionmanagement.dto.*;
import java.util.List;

public interface InspectionService {
    InspectionResponse create(InspectionRequest request);
    List<InspectionResponse> getAll();
    InspectionResponse getById(Long id);
    List<InspectionResponse> getBySite(Long siteId);
    InspectionResponse start(Long id);
    InspectionResultResponse submitResult(Long id, InspectionResultRequest request);
    List<InspectionResultResponse> getResults(Long id);
    InspectionResponse complete(Long id);
}