
package com.example.inspectionmanagement.entity;

import com.example.inspectionmanagement.enums.SettingScope;
import com.example.inspectionmanagement.enums.SettingValueType;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "system_settings",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_setting_scope_key",
                columnNames = {"scope_key", "setting_key"}
        )
)
public class SystemSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SettingScope scope;

    @Column(name = "scope_key", nullable = false, length = 60)
    private String scopeKey;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    @Column(name = "setting_key", nullable = false, length = 100)
    private String settingKey;

    @Column(name = "setting_value", nullable = false, length = 2000)
    private String settingValue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SettingValueType valueType;

    @Column(length = 500)
    private String description;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public SettingScope getScope() { return scope; }
    public void setScope(SettingScope v) { scope = v; }
    public String getScopeKey() { return scopeKey; }
    public void setScopeKey(String v) { scopeKey = v; }
    public Organization getOrganization() { return organization; }
    public void setOrganization(Organization v) { organization = v; }
    public String getSettingKey() { return settingKey; }
    public void setSettingKey(String v) { settingKey = v; }
    public String getSettingValue() { return settingValue; }
    public void setSettingValue(String v) { settingValue = v; }
    public SettingValueType getValueType() { return valueType; }
    public void setValueType(SettingValueType v) { valueType = v; }
    public String getDescription() { return description; }
    public void setDescription(String v) { description = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
