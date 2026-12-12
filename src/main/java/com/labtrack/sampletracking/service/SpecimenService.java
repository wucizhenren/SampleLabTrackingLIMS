
package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.model.Specimen;
import com.labtrack.sampletracking.model.SpecimenOrderItem;
import com.labtrack.sampletracking.model.OrderItem;

import com.labtrack.sampletracking.repository.SpecimenRepository;
import com.labtrack.sampletracking.repository.SpecimenOrderItemRepository;
import com.labtrack.sampletracking.repository.OrderItemRepository;

import com.labtrack.sampletracking.util.NumberGenerator;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class SpecimenService {

    private final SpecimenRepository specimenRepository;
    private final SpecimenOrderItemRepository specimenOrderItemRepository;
    private final OrderItemRepository orderItemRepository;
    private final NumberGenerator numberGenerator;
    private final SpecimenStateMachine specimenStateMachine;

    public SpecimenService(
            SpecimenRepository specimenRepository,
            SpecimenOrderItemRepository specimenOrderItemRepository,
            OrderItemRepository orderItemRepository,
            NumberGenerator numberGenerator,
            SpecimenStateMachine specimenStateMachine) {

        this.specimenRepository = specimenRepository;
        this.specimenOrderItemRepository = specimenOrderItemRepository;
        this.orderItemRepository = orderItemRepository;
        this.numberGenerator = numberGenerator;
        this.specimenStateMachine = specimenStateMachine;
    }

    /**
     * 创建样本
     */
    public Specimen createSpecimen(Specimen specimen) {

        if (specimen == null) {
            throw new IllegalArgumentException(
                    "Specimen cannot be null");
        }

        if (specimen.getPatientId() == null) {
            throw new IllegalArgumentException(
                    "Patient ID is required");
        }

        if (specimen.getSpecimenType() == null ||
                specimen.getSpecimenType().isBlank()) {
            throw new IllegalArgumentException(
                    "Specimen type cannot be empty");
        }

        if (specimen.getCollectedAt() == null) {
            throw new IllegalArgumentException(
                    "Collection time is required");
        }

        specimen.setSpecimenNo(numberGenerator.generateSpecimenNo());

        if (specimen.getCurrentStatus() == null ||
                specimen.getCurrentStatus().isBlank()) {
            specimen.setCurrentStatus(
                    specimenStateMachine.getInitialStatus());
        }

        if (specimen.getQualityStatus() == null ||
                specimen.getQualityStatus().isBlank()) {
            specimen.setQualityStatus("PENDING");
        }

        return specimenRepository.save(specimen);
    }

    /**
     * 根据 ID 查询样本
     */
    @Transactional(readOnly = true)
    public Specimen getSpecimenById(Long specimenId) {

        return specimenRepository.findById(specimenId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Specimen not found: " + specimenId));
    }

    /**
     * 根据样本编号查询样本
     */
    @Transactional(readOnly = true)
    public Specimen getSpecimenByNo(String specimenNo) {

        if (specimenNo == null || specimenNo.isBlank()) {
            throw new IllegalArgumentException(
                    "Specimen number cannot be empty");
        }

        return specimenRepository.findBySpecimenNo(
                        specimenNo.trim())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Specimen not found: " + specimenNo));
    }

    /**
     * 查询全部样本
     */
    @Transactional(readOnly = true)
    public List<Specimen> getAllSpecimens() {

        return specimenRepository.findAll();
    }

    /**
     * 根据患者 ID 和样本状态搜索样本
     *
     * 两个参数均为空时返回全部样本；
     * 只传一个参数时按该参数筛选；
     * 两个参数均传入时取交集。
     */
    @Transactional(readOnly = true)
    public List<Specimen> searchSpecimens(
            Long patientId,
            String currentStatus) {

        if (patientId == null &&
                (currentStatus == null || currentStatus.isBlank())) {
            return getAllSpecimens();
        }

        if (patientId != null &&
                (currentStatus == null || currentStatus.isBlank())) {
            return specimenRepository.findByPatientId(patientId);
        }

        if (patientId == null) {
            return specimenRepository.findByCurrentStatus(
                    currentStatus.trim());
        }

        List<Specimen> patientSpecimens =
                specimenRepository.findByPatientId(patientId);

        List<Specimen> result = new ArrayList<>();

        for (Specimen specimen : patientSpecimens) {
            if (currentStatus.trim().equals(
                    specimen.getCurrentStatus())) {
                result.add(specimen);
            }
        }

        return result;
    }

    /**
     * 修改样本基本信息
     */
    public Specimen updateSpecimenInfo(
            Long specimenId,
            Specimen updatedSpecimen) {

        if (updatedSpecimen == null) {
            throw new IllegalArgumentException(
                    "Updated specimen cannot be null");
        }

        Specimen existingSpecimen =
                getSpecimenById(specimenId);

        if (updatedSpecimen.getSpecimenType() == null ||
                updatedSpecimen.getSpecimenType().isBlank()) {
            throw new IllegalArgumentException(
                    "Specimen type cannot be empty");
        }

        if (updatedSpecimen.getPatientId() == null) {
            throw new IllegalArgumentException(
                    "Patient ID is required");
        }

        existingSpecimen.setPatientId(
                updatedSpecimen.getPatientId());
        existingSpecimen.setSpecimenType(
                updatedSpecimen.getSpecimenType());
        existingSpecimen.setContainerType(
                updatedSpecimen.getContainerType());
        existingSpecimen.setCollectedAt(
                updatedSpecimen.getCollectedAt());
        existingSpecimen.setCollectorId(
                updatedSpecimen.getCollectorId());
        existingSpecimen.setCurrentLocation(
                updatedSpecimen.getCurrentLocation());
        existingSpecimen.setStorageTemperature(
                updatedSpecimen.getStorageTemperature());
        existingSpecimen.setExpireAt(
                updatedSpecimen.getExpireAt());
        existingSpecimen.setRemark(
                updatedSpecimen.getRemark());

        return specimenRepository.save(existingSpecimen);
    }

    /**
     * 更新样本生命周期状态
     */
    public Specimen updateSpecimenStatus(
            Long specimenId,
            String newStatus) {

        if (newStatus == null || newStatus.isBlank()) {
            throw new IllegalArgumentException(
                    "New status cannot be empty");
        }

        Specimen specimen = getSpecimenById(specimenId);

        specimenStateMachine.validateTransition(
                specimen.getCurrentStatus(),
                newStatus);

        specimen.setCurrentStatus(newStatus);

        return specimenRepository.save(specimen);
    }

    /**
     * 更新样本质量状态
     */
    public Specimen updateQualityStatus(
            Long specimenId,
            String qualityStatus) {

        if (qualityStatus == null ||
                qualityStatus.isBlank()) {
            throw new IllegalArgumentException(
                    "Quality status cannot be empty");
        }

        Specimen specimen = getSpecimenById(specimenId);

        specimen.setQualityStatus(qualityStatus);

        return specimenRepository.save(specimen);
    }

    /**
     * 将检验申请项目关联到样本
     */
    public List<SpecimenOrderItem> linkOrderItems(
            Long specimenId,
            List<Long> orderItemIds) {

        if (orderItemIds == null || orderItemIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Order item IDs cannot be empty");
        }

        Specimen specimen = getSpecimenById(specimenId);

        List<SpecimenOrderItem> existingLinks =
                specimenOrderItemRepository.findBySpecimenId(
                        specimenId);

        List<SpecimenOrderItem> newLinks = new ArrayList<>();

        for (Long orderItemId : orderItemIds) {

            if (orderItemId == null) {
                throw new IllegalArgumentException(
                        "Order item ID cannot be null");
            }

            boolean alreadyLinked = existingLinks.stream()
                    .anyMatch(link ->
                            link.getOrderItem() != null &&
                            Objects.equals(
                                    link.getOrderItem().getId(),
                                    orderItemId));

            if (alreadyLinked) {
                continue;
            }

            OrderItem orderItem = orderItemRepository.findById(
                    orderItemId)
                    .orElseThrow(() ->
                            new EntityNotFoundException(
                                    "Order item not found: " + orderItemId));

            SpecimenOrderItem link = new SpecimenOrderItem();
            link.setSpecimen(specimen);
            link.setOrderItem(orderItem);
            link.setLinkedAt(LocalDateTime.now());

            newLinks.add(link);
        }

        return specimenOrderItemRepository.saveAll(newLinks);
    }

    /**
     * 查询样本关联的检验申请项目
     */
    @Transactional(readOnly = true)
    public List<SpecimenOrderItem> getSpecimenOrderItems(
            Long specimenId) {

        if (!specimenRepository.existsById(specimenId)) {
            throw new EntityNotFoundException(
                    "Specimen not found: " + specimenId);
        }

        return specimenOrderItemRepository.findBySpecimenId(
                specimenId);
    }
}
