
package com.labtrack.sampletracking.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO for creating a specimen.
 */
public class SpecimenRequest {

    @NotNull(message = "Patient ID cannot be null")
    @Positive(message = "Patient ID must be positive")
    private Long patientId;

    @NotBlank(message = "Specimen type cannot be blank")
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

    private BigDecimal storageTemperature;

    private java.time.LocalDateTime expireAt;

    @Size(max = 500, message = "Remark cannot exceed 500 characters")
    private String remark;

    private List<@NotNull @Positive Long> orderItemIds;

    public SpecimenRequest() {
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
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
    }

    public BigDecimal getStorageTemperature() {
        return storageTemperature;
    }

    public void setStorageTemperature(BigDecimal storageTemperature) {
        this.storageTemperature = storageTemperature;
    }

    public java.time.LocalDateTime getExpireAt() {
        return expireAt;
    }

    public void setExpireAt(java.time.LocalDateTime expireAt) {
        this.expireAt = expireAt;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public List<Long> getOrderItemIds() {
        return orderItemIds;
    }

    public void setOrderItemIds(List<Long> orderItemIds) {
        this.orderItemIds = orderItemIds;
    }
}
