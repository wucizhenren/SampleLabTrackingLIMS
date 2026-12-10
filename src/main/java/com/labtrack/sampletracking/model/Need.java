package com.labtrack.sampletracking.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing a specimen handling need.
 * Maps to the need table in the database.
 */
@Entity
@Table(
        name = "need",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_need_need_no",
                        columnNames = "need_no"
                )
        }
)
public class Need {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "need_no", nullable = false, length = 64)
    private String needNo;

    @Column(name = "specimen_id", nullable = false)
    private Long specimenId;

    @Column(name = "source_event_id")
    private Long sourceEventId;

    @Column(name = "source_alert_id")
    private Long sourceAlertId;

    @Column(name = "need_type", nullable = false, length = 32)
    private String needType = "SAMPLE_UNAVAILABLE";

    @Column(name = "reason_type", nullable = false, length = 64)
    private String reasonType;

    @Column(name = "need_status", nullable = false, length = 32)
    private String needStatus = "PENDING_SEND";

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "target_department", length = 100)
    private String targetDepartment;

    @Column(name = "target_user_id")
    private Long targetUserId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "handled_at")
    private LocalDateTime handledAt;

    @Column(name = "handler_id")
    private Long handlerId;

    @Column(name = "handle_result", length = 500)
    private String handleResult;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Need() {
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
        if (needType == null) {
            needType = "SAMPLE_UNAVAILABLE";
        }
        if (needStatus == null) {
            needStatus = "PENDING_SEND";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNeedNo() {
        return needNo;
    }

    public void setNeedNo(String needNo) {
        this.needNo = needNo;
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

    public String getNeedType() {
        return needType;
    }

    public void setNeedType(String needType) {
        this.needType = needType;
    }

    public String getReasonType() {
        return reasonType;
    }

    public void setReasonType(String reasonType) {
        this.reasonType = reasonType;
    }

    public String getNeedStatus() {
        return needStatus;
    }

    public void setNeedStatus(String needStatus) {
        this.needStatus = needStatus;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }

    public LocalDateTime getHandledAt() {
        return handledAt;
    }

    public void setHandledAt(LocalDateTime handledAt) {
        this.handledAt = handledAt;
    }

    public Long getHandlerId() {
        return handlerId;
    }

    public void setHandlerId(Long handlerId) {
        this.handlerId = handlerId;
    }

    public String getHandleResult() {
        return handleResult;
    }

    public void setHandleResult(String handleResult) {
        this.handleResult = handleResult;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}