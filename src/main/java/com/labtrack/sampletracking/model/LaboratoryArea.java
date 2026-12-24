package com.labtrack.sampletracking.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SourceType;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "laboratory_area",
        uniqueConstraints = @UniqueConstraint(name = "uk_laboratory_area_area_no", columnNames = "area_no"),
        indexes = {
                @Index(name = "idx_laboratory_area_building_id", columnList = "building_id"),
                @Index(name = "idx_laboratory_area_enabled", columnList = "enabled")
        }
)
public class LaboratoryArea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "building_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_laboratory_area_building"))
    private Building building;

    @Column(name = "area_no", nullable = false, length = 64)
    private String areaNo;

    @Column(name = "area_name", nullable = false, length = 100)
    private String areaName;

    @Column(name = "floor_no")
    private Integer floorNo;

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

    protected LaboratoryArea() {
    }

    public LaboratoryArea(Building building, String areaNo, String areaName, Integer floorNo,
            String description, boolean enabled) {
        update(building, areaNo, areaName, floorNo, description, enabled);
    }

    public void update(Building building, String areaNo, String areaName, Integer floorNo,
            String description, boolean enabled) {
        this.building = building;
        this.areaNo = areaNo;
        this.areaName = areaName;
        this.floorNo = floorNo;
        this.description = description;
        this.enabled = (byte) (enabled ? 1 : 0);
    }

    public Long getId() {
        return id;
    }

    public Building getBuilding() {
        return building;
    }

    public String getAreaNo() {
        return areaNo;
    }

    public String getAreaName() {
        return areaName;
    }

    public Integer getFloorNo() {
        return floorNo;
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
