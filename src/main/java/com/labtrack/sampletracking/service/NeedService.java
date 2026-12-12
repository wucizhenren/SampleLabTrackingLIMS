
package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.model.Need;
import com.labtrack.sampletracking.model.SpecimenEvent;
import com.labtrack.sampletracking.model.Alert;

import com.labtrack.sampletracking.repository.NeedRepository;
import com.labtrack.sampletracking.repository.SpecimenEventRepository;
import com.labtrack.sampletracking.repository.AlertRepository;

import com.labtrack.sampletracking.util.NumberGenerator;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class NeedService {

    private final NeedRepository needRepository;
    private final SpecimenEventRepository specimenEventRepository;
    private final AlertRepository alertRepository;
    private final NumberGenerator numberGenerator;

    private static final Set<String> VALID_REASONS = Set.of(
            "WRONG_SPECIMEN",
            "HEMOLYSIS",
            "CLOT",
            "PROCESSING_FAILURE",
            "TEMPERATURE_ABNORMAL",
            "SHELF_LIFE_EXPIRED",
            "TRANSPORT_TIMEOUT",
            "OTHER"
    );

    private static final Set<String> VALID_STATUSES = Set.of(
            "PENDING_SEND",
            "SENT",
            "RECEIVED",
            "PROCESSING",
            "COMPLETED",
            "CANCELLED"
    );

    public NeedService(
            NeedRepository needRepository,
            SpecimenEventRepository specimenEventRepository,
            AlertRepository alertRepository,
            NumberGenerator numberGenerator) {

        this.needRepository = needRepository;
        this.specimenEventRepository = specimenEventRepository;
        this.alertRepository = alertRepository;
        this.numberGenerator = numberGenerator;
    }

    /**
     * 创建处理需求
     */
    public Need createNeed(Need need) {

        if (need == null) {
            throw new IllegalArgumentException("Need cannot be null");
        }

        if (need.getSpecimen() == null) {
            throw new IllegalArgumentException("Specimen is required");
        }

        if (need.getReasonType() == null ||
                !VALID_REASONS.contains(need.getReasonType())) {
            throw new IllegalArgumentException("Invalid need reason type");
        }

        need.setNeedNo(numberGenerator.generateNeedNo());
        need.setNeedType("SAMPLE_UNAVAILABLE");
        need.setNeedStatus("PENDING_SEND");

        if (need.getCreatedAt() == null) {
            need.setCreatedAt(LocalDateTime.now());
        }

        return needRepository.save(need);
    }

    /**
     * 根据样本事件生成处理需求
     */
    public Need generateNeedFromEvent(
            Long eventId,
            String reasonType,
            String description) {

        SpecimenEvent event = specimenEventRepository.findById(eventId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Specimen event not found: " + eventId));

        if (event.getSpecimen() == null) {
            throw new IllegalArgumentException(
                    "The event is not associated with a specimen");
        }

        Need need = new Need();
        need.setSpecimen(event.getSpecimen());
        need.setSourceEvent(event);
        need.setReasonType(reasonType);
        need.setDescription(description);

        return createNeed(need);
    }

    /**
     * 根据告警生成处理需求
     */
    public Need generateNeedFromAlert(
            Long alertId,
            String reasonType,
            String description) {

        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Alert not found: " + alertId));

        if (alert.getSpecimen() == null) {
            throw new IllegalArgumentException(
                    "The alert is not associated with a specimen");
        }

        Need need = new Need();
        need.setSpecimen(alert.getSpecimen());
        need.setSourceAlert(alert);
        need.setReasonType(reasonType);
        need.setDescription(description);

        return createNeed(need);
    }

    /**
     * 发送处理需求
     */
    public Need sendNeed(Long needId) {

        Need need = getNeedById(needId);

        if (!"PENDING_SEND".equals(need.getNeedStatus())) {
            throw new IllegalStateException(
                    "Only pending needs can be sent");
        }

        need.setNeedStatus("SENT");
        need.setSentAt(LocalDateTime.now());

        return needRepository.save(need);
    }

    /**
     * 接收处理需求
     */
    public Need receiveNeed(Long needId) {

        Need need = getNeedById(needId);

        if (!"SENT".equals(need.getNeedStatus())) {
            throw new IllegalStateException(
                    "Only sent needs can be received");
        }

        need.setNeedStatus("RECEIVED");

        return needRepository.save(need);
    }

    /**
     * 分配处理人员
     */
    public Need assignHandler(Long needId, Long handlerId) {

        if (handlerId == null) {
            throw new IllegalArgumentException("Handler ID is required");
        }

        Need need = getNeedById(needId);

        if (!"RECEIVED".equals(need.getNeedStatus()) &&
                !"PROCESSING".equals(need.getNeedStatus())) {
            throw new IllegalStateException(
                    "Handler can only be assigned to received or processing needs");
        }

        need.setHandlerId(handlerId);
        need.setNeedStatus("PROCESSING");

        return needRepository.save(need);
    }

    /**
     * 更新处理需求状态
     */
    public Need updateNeedStatus(Long needId, String newStatus) {

        if (newStatus == null ||
                !VALID_STATUSES.contains(newStatus)) {
            throw new IllegalArgumentException("Invalid need status");
        }

        Need need = getNeedById(needId);

        String currentStatus = need.getNeedStatus();

        boolean validTransition =
                ("PENDING_SEND".equals(currentStatus) &&
                        ("SENT".equals(newStatus) ||
                                "CANCELLED".equals(newStatus)))
                ||
                ("SENT".equals(currentStatus) &&
                        ("RECEIVED".equals(newStatus) ||
                                "CANCELLED".equals(newStatus)))
                ||
                ("RECEIVED".equals(currentStatus) &&
                        ("PROCESSING".equals(newStatus) ||
                                "CANCELLED".equals(newStatus)))
                ||
                ("PROCESSING".equals(currentStatus) &&
                        ("COMPLETED".equals(newStatus) ||
                                "CANCELLED".equals(newStatus)));

        if (!validTransition) {
            throw new IllegalStateException(
                    "Invalid need status transition: "
                            + currentStatus + " -> " + newStatus);
        }

        need.setNeedStatus(newStatus);

        if ("COMPLETED".equals(newStatus)) {
            need.setHandledAt(LocalDateTime.now());
        }

        return needRepository.save(need);
    }

    /**
     * 完成处理需求
     */
    public Need completeNeed(Long needId, String handleResult) {

        if (handleResult == null || handleResult.isBlank()) {
            throw new IllegalArgumentException(
                    "Handle result cannot be empty");
        }

        Need need = getNeedById(needId);

        if (!"PROCESSING".equals(need.getNeedStatus())) {
            throw new IllegalStateException(
                    "Only processing needs can be completed");
        }

        need.setNeedStatus("COMPLETED");
        need.setHandledAt(LocalDateTime.now());
        need.setHandleResult(handleResult);

        return needRepository.save(need);
    }

    /**
     * 根据 ID 查询处理需求
     */
    @Transactional(readOnly = true)
    public Need getNeedById(Long needId) {

        return needRepository.findById(needId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Need not found: " + needId));
    }

    /**
     * 根据样本 ID 查询处理需求
     */
    @Transactional(readOnly = true)
    public List<Need> getNeedsBySpecimen(Long specimenId) {

        return needRepository.findBySpecimenId(specimenId);
    }
}
