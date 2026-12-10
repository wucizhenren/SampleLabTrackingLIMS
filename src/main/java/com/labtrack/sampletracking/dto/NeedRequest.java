
package com.labtrack.sampletracking.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO for creating a specimen processing need.
 */
public class NeedRequest {

    @NotNull(message = "Specimen ID is required")
    @Positive(message = "Specimen ID must be positive")
    private Long specimenId;

    @Positive(message = "Source event ID must be positive")
    private Long sourceEventId;

    @Positive(message = "Source alert ID must be positive")
    private Long sourceAlertId;

    @NotBlank(message = "Reason type is required")
    @Size(max = 64, message = "Reason type must not exceed 64 characters")
    @Pattern(
        regexp = "WRONG_SPECIMEN|HEMOLYSIS|CLOT|PROCESSING_FAILURE|TEMPERATURE_ABNORMAL|SHELF_LIFE_EXPIRED|TRANSPORT_TIMEOUT|OTHER",
        message = "Invalid reason type"
    )
    private String reasonType;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    @Size(max = 100, message = "Target department must not exceed 100 characters")
    private String targetDepartment;

    @Positive(message = "Target user ID must be positive")
    private Long targetUserId;

    public NeedRequest() {
    }

    public Long getSpecimenId() {
        return specimenId;
    }

    public void setSpecimenId(Long specimenId) {
        this.specimenId = specimenId;
    }

    public Long getSourceEventId() {
        return sourceEventId;
    }

    public void setSourceEventId(Long sourceEventId) {
        this.sourceEventId = sourceEventId;
    }

    public Long getSourceAlertId() {
        return sourceAlertId;
    }

    public void setSourceAlertId(Long sourceAlertId) {
        this.sourceAlertId = sourceAlertId;
    }

    public String getReasonType() {
        return reasonType;
    }

    public void setReasonType(String reasonType) {
        this.reasonType = reasonType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTargetDepartment() {
        return targetDepartment;
    }

    public void setTargetDepartment(String targetDepartment) {
        this.targetDepartment = targetDepartment;
    }

    public Long getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(Long targetUserId) {
        this.targetUserId = targetUserId;
    }
}
