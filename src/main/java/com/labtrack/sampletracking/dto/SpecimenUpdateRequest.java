
package com.labtrack.sampletracking.dto.request;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for updating specimen information.
 */
public class SpecimenUpdateRequest {

    @Size(max = 32, message = "Specimen type cannot exceed 32 characters")
    private String specimenType;

    @Size(max = 64, message = "Container type cannot exceed 64 characters")
    private String containerType;

    @Positive(message = "Collector ID must be positive")
    private Long collectorId;

    @Size(max = 128, message = "Current location cannot exceed 128 characters")
    private String currentLocation;

    @Positive(message = "Current node ID must be positive")
    private Long currentNodeId;

    private boolean currentNodeIdProvided;

    private BigDecimal storageTemperature;

    private LocalDateTime expireAt;

    @Size(max = 500, message = "Remark cannot exceed 500 characters")
    private String remark;

    public SpecimenUpdateRequest() {
    }

    public String getSpecimenType() {
        return specimenType;
    }

    public void setSpecimenType(String specimenType) {
        this.specimenType = specimenType;
    }

    public String getContainerType() {
        return containerType;
    }

    public void setContainerType(String containerType) {
        this.containerType = containerType;
    }

    public Long getCollectorId() {
        return collectorId;
    }

    public void setCollectorId(Long collectorId) {
        this.collectorId = collectorId;
    }

    public String getCurrentLocation() {
        return currentLocation;
    }

    public void setCurrentLocation(String currentLocation) {
        this.currentLocation = currentLocation;
    }

    public Long getCurrentNodeId() {
        return currentNodeId;
    }

    public void setCurrentNodeId(Long currentNodeId) {
        this.currentNodeId = currentNodeId;
        this.currentNodeIdProvided = true;
    }

    public boolean hasCurrentNodeId() {
        return currentNodeIdProvided;
    }

    public BigDecimal getStorageTemperature() {
        return storageTemperature;
    }

    public void setStorageTemperature(BigDecimal storageTemperature) {
        this.storageTemperature = storageTemperature;
    }

    public LocalDateTime getExpireAt() {
        return expireAt;
    }

    public void setExpireAt(LocalDateTime expireAt) {
        this.expireAt = expireAt;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
