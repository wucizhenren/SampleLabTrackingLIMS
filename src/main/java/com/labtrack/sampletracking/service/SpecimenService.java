
package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.Exceptions.SpecimenNotFoundException;
import com.labtrack.sampletracking.dto.request.SpecimenRequest;
import com.labtrack.sampletracking.dto.request.SpecimenStatusRequest;
import com.labtrack.sampletracking.dto.request.SpecimenUpdateRequest;
import com.labtrack.sampletracking.dto.response.SpecimenResponse;
import com.labtrack.sampletracking.model.OrderItem;
import com.labtrack.sampletracking.model.Specimen;
import com.labtrack.sampletracking.model.SpecimenOrderItem;
import com.labtrack.sampletracking.repository.OrderItemRepository;
import com.labtrack.sampletracking.repository.SpecimenOrderItemRepository;
import com.labtrack.sampletracking.repository.SpecimenRepository;
import com.labtrack.sampletracking.util.ConvertUtil;
import com.labtrack.sampletracking.util.NumberGenerator;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for specimen operations.
 */
@Service
@Transactional
public class SpecimenService {

    private final SpecimenRepository specimenRepository;
    private final SpecimenOrderItemRepository specimenOrderItemRepository;
    private final OrderItemRepository orderItemRepository;
    private final SpecimenStateMachine specimenStateMachine;
    private final SpecimenEventService specimenEventService;
    private final SceneNodeService sceneNodeService;
    private final ConvertUtil convertUtil;

    public SpecimenService(
            SpecimenRepository specimenRepository,
            SpecimenOrderItemRepository specimenOrderItemRepository,
            OrderItemRepository orderItemRepository,
            SpecimenStateMachine specimenStateMachine,
            SpecimenEventService specimenEventService,
            SceneNodeService sceneNodeService) {

        this.specimenRepository = specimenRepository;
        this.specimenOrderItemRepository = specimenOrderItemRepository;
        this.orderItemRepository = orderItemRepository;
        this.specimenStateMachine = specimenStateMachine;
        this.specimenEventService = specimenEventService;
        this.sceneNodeService = sceneNodeService;
        this.convertUtil = new ConvertUtil();
    }

    /**
     * 创建样本。
     *
     * @param request 样本创建请求
     * @return 创建后的样本信息
     */
    public SpecimenResponse createSpecimen(SpecimenRequest request) {
        sceneNodeService.validateReference(request.getCurrentNodeId());

        Specimen specimen = new Specimen();

        specimen.setSpecimenNo(NumberGenerator.generateSpecimenNo());
        specimen.setPatientId(request.getPatientId());
        specimen.setSpecimenType(request.getSpecimenType());
        specimen.setContainerType(request.getContainerType());

        // SpecimenRequest 不包含 collectedAt，由系统记录采集时间。
        specimen.setCollectedAt(LocalDateTime.now());

        specimen.setCollectorId(request.getCollectorId());
        specimen.setCurrentStatus(specimenStateMachine.getInitialStatus());
        specimen.setQualityStatus("PENDING");
        specimen.setCurrentLocation(request.getCurrentLocation());
        specimen.setCurrentNodeId(request.getCurrentNodeId());
        specimen.setStorageTemperature(request.getStorageTemperature());
        specimen.setExpireAt(request.getExpireAt());
        specimen.setRemark(request.getRemark());

        Specimen savedSpecimen = specimenRepository.save(specimen);

        // 建立样本与检验申请项目的关联。
        if (request.getOrderItemIds() != null
                && !request.getOrderItemIds().isEmpty()) {

            linkOrderItems(
                    savedSpecimen.getId(),
                    request.getOrderItemIds()
            );
        }

        return convertUtil.convertToSpecimenResponse(savedSpecimen);
    }

    /**
     * 根据 ID 查询样本。
     *
     * @param id 样本 ID
     * @return 样本信息
     */
    @NotNull
    @Transactional(readOnly = true)
    public SpecimenResponse getSpecimenById(Long id) {

        Specimen specimen = specimenRepository.findById(id)
                .orElseThrow(() -> new SpecimenNotFoundException(
                        "Specimen not found with ID: " + id));

        return convertUtil.convertToSpecimenResponse(specimen);
    }

    /**
     * 根据样本编号查询样本。
     *
     * @param specimenNo 样本编号
     * @return 样本信息
     */
    @NotNull
    @Transactional(readOnly = true)
    public SpecimenResponse getSpecimenByNo(String specimenNo) {

        Specimen specimen =
                specimenRepository.findBySpecimenNo(specimenNo);

        if (specimen == null) {
            throw new SpecimenNotFoundException(
                    "Specimen not found with number: " + specimenNo);
        }

        return convertUtil.convertToSpecimenResponse(specimen);
    }

    /**
     * 查询所有样本。
     *
     * @return 样本列表
     */
    @Transactional(readOnly = true)
    public List<SpecimenResponse> getAllSpecimens() {

        List<Specimen> specimens = specimenRepository.findAll();

        return convertUtil.convertToSpecimenResponse(specimens);
    }

    /**
     * 搜索样本。
     *
     * 支持根据患者 ID、样本状态和样本类型筛选。
     *
     * @param patientId 患者 ID
     * @param currentStatus 样本当前状态
     * @param specimenType 样本类型
     * @return 符合条件的样本列表
     */
    @Transactional(readOnly = true)
    public List<SpecimenResponse> searchSpecimens(
            Long patientId,
            String currentStatus,
            String specimenType) {

        List<Specimen> specimens = specimenRepository.findAll();

        List<Specimen> filteredSpecimens = specimens.stream()
                .filter(specimen ->
                        patientId == null
                                || patientId.equals(specimen.getPatientId()))
                .filter(specimen ->
                        currentStatus == null
                                || currentStatus.trim().isEmpty()
                                || currentStatus.equals(
                                        specimen.getCurrentStatus()))
                .filter(specimen ->
                        specimenType == null
                                || specimenType.trim().isEmpty()
                                || specimenType.equals(
                                        specimen.getSpecimenType()))
                .collect(Collectors.toList());

        return convertUtil.convertToSpecimenResponse(filteredSpecimens);
    }

    /**
     * 修改样本基本信息。
     *
     * @param id 样本 ID
     * @param request 样本更新请求
     * @return 更新后的样本信息
     */
    public SpecimenResponse updateSpecimenInfo(
            Long id,
            SpecimenUpdateRequest request) {

        Specimen specimen = specimenRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new SpecimenNotFoundException(
                        "Specimen not found with ID: " + id));

        if (request.hasCurrentNodeId()) {
            sceneNodeService.validateReference(request.getCurrentNodeId());
            specimen.setCurrentNodeId(request.getCurrentNodeId());
        }

        specimen.setSpecimenType(request.getSpecimenType());
        specimen.setContainerType(request.getContainerType());
        specimen.setCollectorId(request.getCollectorId());
        specimen.setCurrentLocation(request.getCurrentLocation());
        specimen.setStorageTemperature(request.getStorageTemperature());
        specimen.setExpireAt(request.getExpireAt());
        specimen.setRemark(request.getRemark());

        Specimen updatedSpecimen = specimenRepository.save(specimen);

        return convertUtil.convertToSpecimenResponse(updatedSpecimen);
    }

    /**
     * 更新样本生命周期状态。
     *
     * 状态更新和流转事件记录在同一个事务中。
     *
     * @param id 样本 ID
     * @param request 状态更新请求
     * @return 更新后的样本信息
     */
    public SpecimenResponse updateSpecimenStatus(
            Long id,
            SpecimenStatusRequest request) {

        Specimen specimen = specimenRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new SpecimenNotFoundException(
                        "Specimen not found with ID: " + id));

        String oldStatus = specimen.getCurrentStatus();
        String newStatus = request.getTargetStatus();

        // 使用状态机校验状态转换是否合法。
        specimenStateMachine.validateTransition(
                oldStatus,
                newStatus
        );

        Long fromNodeId = null;
        Long toNodeId = request.getToNodeId();
        if (toNodeId != null) {
            sceneNodeService.validateReference(toNodeId);
            fromNodeId = specimen.getCurrentNodeId();
            specimen.setCurrentNodeId(toNodeId);
        }

        specimen.setCurrentStatus(newStatus);

        if (request.getLocation() != null) {
            specimen.setCurrentLocation(request.getLocation());
        }

        Specimen updatedSpecimen = specimenRepository.save(specimen);

        // 记录样本状态变更事件。
        // 当前状态更新和事件记录处于同一事务中。
        specimenEventService.recordEvent(
                id,
                SpecimenEventService.STATUS_CHANGED,
                oldStatus,
                newStatus,
                request.getOperatorId(),
                LocalDateTime.now(),
                request.getLocation(),
                request.getDescription(),
                null,
                fromNodeId,
                toNodeId
        );

        return convertUtil.convertToSpecimenResponse(updatedSpecimen);
    }

    /**
     * 更新样本质量状态。
     *
     * @param id 样本 ID
     * @param qualityStatus 新的质量状态
     * @return 更新后的样本信息
     */
    public SpecimenResponse updateQualityStatus(
            Long id,
            String qualityStatus) {

        if (qualityStatus == null || qualityStatus.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Quality status cannot be empty");
        }

        Specimen specimen = specimenRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new SpecimenNotFoundException(
                        "Specimen not found with ID: " + id));

        specimen.setQualityStatus(qualityStatus);

        Specimen updatedSpecimen = specimenRepository.save(specimen);

        return convertUtil.convertToSpecimenResponse(updatedSpecimen);
    }

    /**
     * 建立样本与检验申请项目的关联。
     *
     * @param specimenId 样本 ID
     * @param orderItemIds 检验申请项目 ID 列表
     * @return 新建立的关联记录
     */
    public List<SpecimenOrderItem> linkOrderItems(
            Long specimenId,
            List<Long> orderItemIds) {

        specimenRepository.findById(specimenId)
                .orElseThrow(() -> new SpecimenNotFoundException(
                        "Specimen not found with ID: " + specimenId));

        List<SpecimenOrderItem> result = new ArrayList<>();

        if (orderItemIds == null || orderItemIds.isEmpty()) {
            return result;
        }

        // 查询当前样本已经关联的项目。
        List<SpecimenOrderItem> existingLinks =
                specimenOrderItemRepository.findBySpecimenId(specimenId);

        for (Long orderItemId : orderItemIds) {

            if (orderItemId == null) {
                throw new IllegalArgumentException(
                        "Order item ID cannot be null");
            }

            // 检查申请项目是否存在。
            OrderItem orderItem = orderItemRepository.findById(orderItemId)
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Order item not found with ID: " + orderItemId));

            // 避免重复建立关联。
            boolean alreadyLinked = existingLinks.stream()
                    .anyMatch(link ->
                            orderItemId.equals(link.getOrderItemId()));

            if (alreadyLinked) {
                continue;
            }

            SpecimenOrderItem link = new SpecimenOrderItem();
            link.setSpecimenId(specimenId);
            link.setOrderItemId(orderItem.getId());

            SpecimenOrderItem savedLink =
                    specimenOrderItemRepository.save(link);

            result.add(savedLink);
            existingLinks.add(savedLink);
        }

        return result;
    }

    /**
     * 查询样本关联的检验申请项目。
     *
     * @param specimenId 样本 ID
     * @return 样本与申请项目的关联记录
     */
    @Transactional(readOnly = true)
    public List<SpecimenOrderItem> getSpecimenOrderItems(
            Long specimenId) {

        if (!specimenRepository.existsById(specimenId)) {
            throw new SpecimenNotFoundException(
                    "Specimen not found with ID: " + specimenId);
        }

        return specimenOrderItemRepository.findBySpecimenId(specimenId);
    }
}
