
package com.labtrack.sampletracking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * DTO for updating specimen status.
 */
public class SpecimenStatusRequest {

    @NotBlank(message = "Target status cannot be blank")
    @Size(max = 32, message = "Target status cannot exceed 32 characters")
    private String targetStatus;

    @NotNull(message = "Operator ID cannot be null")
    @Positive(message = "Operator ID must be positive")
    private Long operatorId;

    @Size(max = 128, message = "Location cannot exceed 128 characters")
    private String location;

    @Positive(message = "Destination node ID must be positive")
    private Long toNodeId;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    public SpecimenStatusRequest() {
    }

    public String getTargetStatus() {
        return targetStatus;
    }

    public void setTargetStatus(String targetStatus) {
        this.targetStatus = targetStatus;
    }

    public Long getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Long operatorId) {
        this.operatorId = operatorId;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Long getToNodeId() {
        return toNodeId;
    }

    public void setToNodeId(Long toNodeId) {
        this.toNodeId = toNodeId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
