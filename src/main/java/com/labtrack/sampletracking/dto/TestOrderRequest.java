
package com.labtrack.sampletracking.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * DTO for creating a test order.
 */
public class TestOrderRequest {

    @NotNull(message = "Patient ID cannot be null")
    @Positive(message = "Patient ID must be positive")
    private Long patientId;

    private Long encounterId;

    private Long doctorId;

    @NotEmpty(message = "Test item IDs cannot be empty")
    private List<@NotNull @Positive Long> testItemIds;

    @Size(max = 255, message = "Remark cannot exceed 255 characters")
    private String remark;

    public TestOrderRequest() {
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getEncounterId() {
        return encounterId;
    }

    public void setEncounterId(Long encounterId) {
        this.encounterId = encounterId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public List<Long> getTestItemIds() {
        return testItemIds;
    }

    public void setTestItemIds(List<Long> testItemIds) {
        this.testItemIds = testItemIds;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
