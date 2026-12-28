
package com.example.inspectionmanagement.repository;

import com.example.inspectionmanagement.entity.SystemSetting;
import com.example.inspectionmanagement.enums.SettingScope;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SystemSettingRepository
        extends JpaRepository<SystemSetting, Long> {

    List<SystemSetting> findByScopeKey(String scopeKey);

    Optional<SystemSetting> findByScopeKeyAndSettingKey(
            String scopeKey, String settingKey
    );

    boolean existsByScopeKeyAndSettingKeyAndIdNot(
            String scopeKey, String settingKey, Long id
    );

    List<SystemSetting> findByScope(SettingScope scope);
}
