
package com.example.inspectionmanagement.service;

import com.example.inspectionmanagement.dto.*;
import java.util.List;

public interface MasterDataService {

    MasterDataResponse create(MasterDataRequest request);

    List<MasterDataResponse> getAll(
            String category, Boolean active
    );

    MasterDataResponse getById(Long id);

    MasterDataResponse update(
            Long id, MasterDataRequest request
    );

    MasterDataResponse updateStatus(Long id, boolean active);
}
