package com.labtrack.sampletracking.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SourceType;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "building",
        uniqueConstraints = @UniqueConstraint(name = "uk_building_building_no", columnNames = "building_no"),
        indexes = {
                @Index(name = "idx_building_enabled", columnList = "enabled")
        }
)
public class Building {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "building_no", nullable = false, length = 64)
    private String buildingNo;

    @Column(name = "building_name", nullable = false, length = 100)
    private String buildingName;

    @Column(name = "building_type", length = 32)
    private String buildingType;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "enabled", nullable = false)
    private byte enabled = 1;

    @CreationTimestamp(source = SourceType.DB)
    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "datetime")
    private LocalDateTime createdAt;

    @UpdateTimestamp(source = SourceType.DB)
    @Column(name = "updated_at", nullable = false, columnDefinition = "datetime")
    private LocalDateTime updatedAt;

    protected Building() {
    }

    public Building(String buildingNo, String buildingName, String buildingType, String description,
            boolean enabled) {
        update(buildingNo, buildingName, buildingType, description, enabled);
    }

    public void update(String buildingNo, String buildingName, String buildingType, String description,
            boolean enabled) {
        this.buildingNo = buildingNo;
        this.buildingName = buildingName;
        this.buildingType = buildingType;
        this.description = description;
        this.enabled = (byte) (enabled ? 1 : 0);
    }

    public Long getId() {
        return id;
    }

    public String getBuildingNo() {
        return buildingNo;
    }

    public String getBuildingName() {
        return buildingName;
    }

    public String getBuildingType() {
        return buildingType;
    }

    public String getDescription() {
        return description;
    }

    public boolean isEnabled() {
        return enabled == 1;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
