
package com.example.inspectionmanagement.repository;

import com.example.inspectionmanagement.entity.MasterDataItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MasterDataRepository
        extends JpaRepository<MasterDataItem, Long> {

    List<MasterDataItem> findByCategoryOrderByDisplayOrderAsc(
            String category
    );

    List<MasterDataItem> findByCategoryAndActiveOrderByDisplayOrderAsc(
            String category, boolean active
    );

    boolean existsByCategoryAndCode(String category, String code);

    boolean existsByCategoryAndCodeAndIdNot(
            String category, String code, Long id
    );
}
