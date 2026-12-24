
package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.Exceptions.InvalidStateTransitionException;
import com.labtrack.sampletracking.Exceptions.AlertNotFoundException;
import com.labtrack.sampletracking.Exceptions.NeedNotFoundException;
import com.labtrack.sampletracking.dto.request.NeedRequest;
import com.labtrack.sampletracking.dto.response.NeedResponse;
import com.labtrack.sampletracking.model.Alert;
import com.labtrack.sampletracking.model.Need;
import com.labtrack.sampletracking.model.SpecimenEvent;
import com.labtrack.sampletracking.repository.AlertRepository;
import com.labtrack.sampletracking.repository.NeedRepository;
import com.labtrack.sampletracking.repository.SpecimenEventRepository;
import com.labtrack.sampletracking.util.ConvertUtil;
import com.labtrack.sampletracking.util.NumberGenerator;

import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.Predicate;
import jakarta.validation.constraints.NotNull;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class NeedService {

    private final NeedRepository needRepository;
    private final SpecimenEventRepository specimenEventRepository;
    private final AlertRepository alertRepository;
    private final ConvertUtil convertUtil;

    public NeedService(
            NeedRepository needRepository,
            SpecimenEventRepository specimenEventRepository,
            AlertRepository alertRepository) {

        this.needRepository = needRepository;
        this.specimenEventRepository = specimenEventRepository;
        this.alertRepository = alertRepository;
        this.convertUtil = new ConvertUtil();
    }

    /**
     * 创建样本不可用处理需求。
     */
    public NeedResponse createNeed(NeedRequest request) {

        Need need = new Need();

        need.setNeedNo(NumberGenerator.generateNeedNo());
        need.setSpecimenId(request.getSpecimenId());
        need.setSourceEventId(request.getSourceEventId());
        need.setSourceAlertId(request.getSourceAlertId());
        need.setNeedType("SAMPLE_UNAVAILABLE");
        need.setReasonType(request.getReasonType());
        need.setNeedStatus("PENDING_SEND");
        need.setDescription(request.getDescription());
        need.setTargetDepartment(request.getTargetDepartment());
        need.setTargetUserId(request.getTargetUserId());

        Need savedNeed = needRepository.save(need);

        return convertUtil.convertToNeedResponse(savedNeed);
    }

    /**
     * 根据样本流转事件生成处理需求。
     */
    public NeedResponse generateNeedFromEvent(
            Long eventId,
            String reasonType) {

        SpecimenEvent event = specimenEventRepository.findById(eventId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Specimen event not found with ID: " + eventId));

        validateReasonType(reasonType);

        Need need = new Need();

        need.setNeedNo(NumberGenerator.generateNeedNo());
        need.setSpecimenId(event.getSpecimenId());
        need.setSourceEventId(event.getId());
        need.setNeedType("SAMPLE_UNAVAILABLE");
        need.setReasonType(reasonType);
        need.setNeedStatus("PENDING_SEND");
        need.setDescription(event.getDescription());

        Need savedNeed = needRepository.save(need);

        return convertUtil.convertToNeedResponse(savedNeed);
    }

    /**
     * 根据告警生成处理需求。
     */
    public NeedResponse generateNeedFromAlert(Long alertId) {

        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new AlertNotFoundException(
                        "Alert not found with ID: " + alertId));

        String reasonType;

        if ("TRANSPORT_TIMEOUT".equals(alert.getAlertType())) {
            reasonType = "TRANSPORT_TIMEOUT";
        } else if ("SHELF_LIFE_EXPIRED".equals(alert.getAlertType())) {
            reasonType = "SHELF_LIFE_EXPIRED";
        } else {
            throw new IllegalArgumentException(
                    "Unsupported alert type: " + alert.getAlertType());
        }

        Need need = new Need();

        need.setNeedNo(NumberGenerator.generateNeedNo());
        need.setSpecimenId(alert.getSpecimenId());
        need.setSourceAlertId(alert.getId());
        need.setNeedType("SAMPLE_UNAVAILABLE");
        need.setReasonType(reasonType);
        need.setNeedStatus("PENDING_SEND");
        need.setDescription(alert.getDescription());

        Need savedNeed = needRepository.save(need);

        return convertUtil.convertToNeedResponse(savedNeed);
    }

    /**
     * 发送处理需求。
     */
    public NeedResponse sendNeed(Long needId) {

        Need need = getNeedEntityById(needId);

        if (!"PENDING_SEND".equals(need.getNeedStatus())) {
            throw new InvalidStateTransitionException(
                    "Only PENDING_SEND needs can be sent.");
        }

        need.setNeedStatus("SENT");
        need.setSentAt(LocalDateTime.now());

        return convertUtil.convertToNeedResponse(
                needRepository.save(need));
    }

    /**
     * 接收处理需求。
     */
    public NeedResponse receiveNeed(Long needId) {

        Need need = getNeedEntityById(needId);

        if (!"SENT".equals(need.getNeedStatus())) {
            throw new InvalidStateTransitionException(
                    "Only SENT needs can be received.");
        }

        need.setNeedStatus("RECEIVED");

        return convertUtil.convertToNeedResponse(
                needRepository.save(need));
    }

    /**
     * 分配处理人员。
     */
    public NeedResponse assignHandler(Long needId, Long handlerId) {

        Need need = getNeedEntityById(needId);

        if (handlerId == null || handlerId <= 0) {
            throw new IllegalArgumentException(
                    "Handler ID must be positive.");
        }

        if (!"RECEIVED".equals(need.getNeedStatus())
                && !"PROCESSING".equals(need.getNeedStatus())) {
            throw new InvalidStateTransitionException(
                    "Handler can only be assigned to RECEIVED or PROCESSING needs.");
        }

        need.setHandlerId(handlerId);
        need.setNeedStatus("PROCESSING");

        return convertUtil.convertToNeedResponse(
                needRepository.save(need));
    }

    /**
     * 更新处理需求状态。
     */
    public NeedResponse updateNeedStatus(
            Long needId,
            String newStatus) {

        Need need = getNeedEntityById(needId);

        if (newStatus == null || newStatus.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Need status cannot be empty.");
        }

        if ("PROCESSING".equals(newStatus) && need.getHandlerId() == null) {
            throw new InvalidStateTransitionException("Assign a handler before processing a need.");
        }
        if ("COMPLETED".equals(newStatus)) {
            throw new InvalidStateTransitionException("Use the completion API to provide a handling result.");
        }

        validateStatusTransition(need.getNeedStatus(), newStatus);

        need.setNeedStatus(newStatus);

        if ("SENT".equals(newStatus)) {
            need.setSentAt(LocalDateTime.now());
        }

        return convertUtil.convertToNeedResponse(
                needRepository.save(need));
    }

    /**
     * 完成处理需求。
     */
    public NeedResponse completeNeed(
            Long needId,
            String handleResult) {

        Need need = getNeedEntityById(needId);

        if (!"PROCESSING".equals(need.getNeedStatus())) {
            throw new InvalidStateTransitionException(
                    "Only PROCESSING needs can be completed.");
        }

        if (need.getHandlerId() == null) {
            throw new InvalidStateTransitionException("Assign a handler before completing a need.");
        }

        if (handleResult == null || handleResult.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Handle result cannot be empty.");
        }

        if (handleResult.length() > 500) {
            throw new IllegalArgumentException(
                    "Handle result must not exceed 500 characters.");
        }

        need.setNeedStatus("COMPLETED");
        need.setHandleResult(handleResult);
        need.setHandledAt(LocalDateTime.now());

        return convertUtil.convertToNeedResponse(
                needRepository.save(need));
    }

    /**
     * 根据 ID 查询处理需求。
     */
    @NotNull
    @Transactional(readOnly = true)
    public NeedResponse getNeedById(Long needId) {

        Need need = getNeedEntityById(needId);

        return convertUtil.convertToNeedResponse(need);
    }

    /**
     * 查询指定样本关联的所有处理需求。
     */
    @Transactional(readOnly = true)
    public List<NeedResponse> getNeedsBySpecimen(Long specimenId) {

        List<Need> needs =
                needRepository.findBySpecimenId(specimenId);

        return convertUtil.convertToNeedResponse(needs);
    }

    @Transactional(readOnly = true)
    public List<NeedResponse> listNeeds(Long specimenId, String needStatus, String reasonType) {
        Specification<Need> filters = (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (specimenId != null) {
                predicates.add(builder.equal(root.get("specimenId"), specimenId));
            }
            if (needStatus != null) {
                List<String> statuses = "PENDING".equals(needStatus)
                        ? List.of(needStatus, "PENDING_SEND")
                        : List.of(needStatus);
                predicates.add(root.get("needStatus").in(statuses));
            }
            if (reasonType != null) {
                predicates.add(builder.equal(root.get("reasonType"), reasonType));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
        return convertUtil.convertToNeedResponse(needRepository.findAll(filters, Sort.by("id")));
    }

    /**
     * 根据 ID 获取 Need 实体。
     */
    private Need getNeedEntityById(Long needId) {

        return needRepository.findById(needId)
                .orElseThrow(() -> new NeedNotFoundException(
                        "Need not found with ID: " + needId));
    }

    /**
     * 验证处理原因是否符合数据库约束。
     */
    private void validateReasonType(String reasonType) {

        List<String> allowedReasons = List.of(
                "WRONG_SPECIMEN",
                "HEMOLYSIS",
                "CLOT",
                "PROCESSING_FAILURE",
                "TEMPERATURE_ABNORMAL",
                "SHELF_LIFE_EXPIRED",
                "TRANSPORT_TIMEOUT",
                "OTHER"
        );

        if (reasonType == null || !allowedReasons.contains(reasonType)) {
            throw new IllegalArgumentException(
                    "Invalid need reason type: " + reasonType);
        }
    }

    /**
     * 验证处理需求状态转换是否合法。
     */
    private void validateStatusTransition(
            String currentStatus,
            String newStatus) {

        boolean valid = switch (currentStatus) {
            case "PENDING_SEND" ->
                    "SENT".equals(newStatus)
                    || "CANCELLED".equals(newStatus);

            case "SENT" ->
                    "RECEIVED".equals(newStatus)
                    || "CANCELLED".equals(newStatus);

            case "RECEIVED" ->
                    "PROCESSING".equals(newStatus)
                    || "CANCELLED".equals(newStatus);

            case "PROCESSING" -> "CANCELLED".equals(newStatus);

            default -> false;
        };

        if (!valid) {
            throw new InvalidStateTransitionException(
                    "Invalid need status transition: "
                            + currentStatus + " -> " + newStatus);
        }
    }
}
