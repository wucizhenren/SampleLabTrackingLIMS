
package com.labtrack.sampletracking.dto.response;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO for returning the complete lifecycle trajectory of a specimen.
 */
public class SpecimenTrajectoryResponse {

    private Long specimenId;

    private String specimenNo;

    private String specimenType;

    private String currentStatus;

    private Long currentNodeId;

    private LocalDateTime collectedAt;

    private LocalDateTime createdAt;

    /**
     * Lifecycle events ordered by event time in ascending order.
     */
    private List<SpecimenEventResponse> events = new ArrayList<>();

    public SpecimenTrajectoryResponse() {
    }

    public Long getSpecimenId() {
        return specimenId;
    }

    public void setSpecimenId(Long specimenId) {
        this.specimenId = specimenId;
    }

    public String getSpecimenNo() {
        return specimenNo;
    }

    public void setSpecimenNo(String specimenNo) {
        this.specimenNo = specimenNo;
    }

    public String getSpecimenType() {
        return specimenType;
    }

    public void setSpecimenType(String specimenType) {
        this.specimenType = specimenType;
    }

    public String getCurrentStatus() {
        return currentStatus;
    }

    public void setCurrentStatus(String currentStatus) {
        this.currentStatus = currentStatus;
    }

    public Long getCurrentNodeId() {
        return currentNodeId;
    }

    public void setCurrentNodeId(Long currentNodeId) {
        this.currentNodeId = currentNodeId;
    }

    public LocalDateTime getCollectedAt() {
        return collectedAt;
    }

    public void setCollectedAt(LocalDateTime collectedAt) {
        this.collectedAt = collectedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<SpecimenEventResponse> getEvents() {
        return events;
    }

    public void setEvents(List<SpecimenEventResponse> events) {
        this.events = events;
    }
}
