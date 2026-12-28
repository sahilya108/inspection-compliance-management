
package com.example.inspectionmanagement.service.impl;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.entity.MasterDataItem;
import com.example.inspectionmanagement.exception.*;
import com.example.inspectionmanagement.repository.MasterDataRepository;
import com.example.inspectionmanagement.service.MasterDataService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MasterDataServiceImpl implements MasterDataService {

    private final MasterDataRepository repository;

    public MasterDataServiceImpl(MasterDataRepository repository) {
        this.repository = repository;
    }

    private String normalize(String value) {
        return value.trim().toUpperCase();
    }

    private MasterDataResponse map(MasterDataItem item) {
        return MasterDataResponse.from(item);
    }

    @Override
    public MasterDataResponse create(MasterDataRequest request) {
        String category = normalize(request.category());
        String code = normalize(request.code());

        if (repository.existsByCategoryAndCode(category, code)) {
            throw new DuplicateResourceException(
                    "Master data code already exists in this category"
            );
        }

        MasterDataItem item = new MasterDataItem();
        item.setCategory(category);
        item.setCode(code);
        item.setLabel(request.label().trim());
        item.setDescription(request.description());
        item.setDisplayOrder(request.displayOrder());

        return map(repository.save(item));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MasterDataResponse> getAll(
            String category, Boolean active
    ) {
        List<MasterDataItem> items;

        if (category != null && active != null) {
            items = repository.findByCategoryAndActiveOrderByDisplayOrderAsc(
                    normalize(category), active
            );
        } else if (category != null) {
            items = repository.findByCategoryOrderByDisplayOrderAsc(
                    normalize(category)
            );
        } else {
            items = repository.findAll();
        }

        return items.stream()
                .filter(item -> active == null || item.isActive() == active)
                .sorted(java.util.Comparator
                        .comparingInt(MasterDataItem::getDisplayOrder))
                .map(this::map)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MasterDataResponse getById(Long id) {
        return map(repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Master data item not found")));
    }

    @Override
    public MasterDataResponse update(
            Long id, MasterDataRequest request
    ) {
        MasterDataItem item = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Master data item not found"));

        String category = normalize(request.category());
        String code = normalize(request.code());

        if (repository.existsByCategoryAndCodeAndIdNot(
                category, code, id)) {
            throw new DuplicateResourceException(
                    "Master data code already exists in this category"
            );
        }

        item.setCategory(category);
        item.setCode(code);
        item.setLabel(request.label().trim());
        item.setDescription(request.description());
        item.setDisplayOrder(request.displayOrder());

        return map(repository.save(item));
    }

    @Override
    public MasterDataResponse updateStatus(Long id, boolean active) {
        MasterDataItem item = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Master data item not found"));

        item.setActive(active);

        return map(repository.save(item));
    }
}
