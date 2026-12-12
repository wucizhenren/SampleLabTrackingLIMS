
package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.model.Specimen;
import com.labtrack.sampletracking.model.SpecimenEvent;

import com.labtrack.sampletracking.repository.SpecimenEventRepository;
import com.labtrack.sampletracking.repository.SpecimenRepository;

import com.labtrack.sampletracking.util.NumberGenerator;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class SpecimenEventService {

    private final SpecimenEventRepository specimenEventRepository;
    private final SpecimenRepository specimenRepository;
    private final NumberGenerator numberGenerator;
    private final SpecimenStateMachine specimenStateMachine;

    public SpecimenEventService(
            SpecimenEventRepository specimenEventRepository,
            SpecimenRepository specimenRepository,
            NumberGenerator numberGenerator,
            SpecimenStateMachine specimenStateMachine) {

        this.specimenEventRepository = specimenEventRepository;
        this.specimenRepository = specimenRepository;
        this.numberGenerator = numberGenerator;
        this.specimenStateMachine = specimenStateMachine;
    }

    /**
     * 记录样本流转事件
     */
    public SpecimenEvent recordEvent(SpecimenEvent event) {

        if (event == null) {
            throw new IllegalArgumentException(
                    "Specimen event cannot be null");
        }

        if (event.getSpecimen() == null ||
                event.getSpecimen().getId() == null) {
            throw new IllegalArgumentException(
                    "Specimen is required");
        }

        if (event.getEventType() == null ||
                event.getEventType().isBlank()) {
            throw new IllegalArgumentException(
                    "Event type cannot be empty");
        }

        if (event.getOperatorId() == null) {
            throw new IllegalArgumentException(
                    "Operator ID is required");
        }

        Specimen specimen = specimenRepository.findById(
                event.getSpecimen().getId())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Specimen not found: "
                                        + event.getSpecimen().getId()));

        // 如果事件包含状态变更，则先校验状态转换
        if (event.getToStatus() != null &&
                !event.getToStatus().isBlank()) {

            String currentStatus = specimen.getCurrentStatus();

            if (event.getFromStatus() != null &&
                    !event.getFromStatus().equals(currentStatus)) {
                throw new IllegalStateException(
                        "Event fromStatus does not match specimen current status");
            }

            specimenStateMachine.validateTransition(
                    currentStatus,
                    event.getToStatus());

            specimen.setCurrentStatus(event.getToStatus());
            specimenRepository.save(specimen);
        }

        event.setSpecimen(specimen);
        event.setEventNo(numberGenerator.generateEventNo());

        if (event.getEventTime() == null) {
            event.setEventTime(LocalDateTime.now());
        }

        return specimenEventRepository.save(event);
    }

    /**
     * 根据 ID 查询事件
     */
    @Transactional(readOnly = true)
    public SpecimenEvent getEventById(Long eventId) {

        return specimenEventRepository.findById(eventId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Specimen event not found: " + eventId));
    }

    /**
     * 根据样本 ID 查询全部事件，按照事件时间升序排列
     */
    @Transactional(readOnly = true)
    public List<SpecimenEvent> getEventsBySpecimenId(
            Long specimenId) {

        return specimenEventRepository
                .findBySpecimenIdOrderByEventTimeAsc(specimenId);
    }

    /**
     * 根据事件类型查询事件
     */
    @Transactional(readOnly = true)
    public List<SpecimenEvent> getEventsByType(String eventType) {

        if (eventType == null || eventType.isBlank()) {
            throw new IllegalArgumentException(
                    "Event type cannot be empty");
        }

        return specimenEventRepository.findByEventType(
                eventType.trim());
    }

    /**
     * 根据时间范围查询事件
     */
    @Transactional(readOnly = true)
    public List<SpecimenEvent> getEventsByTimeRange(
            LocalDateTime startTime,
            LocalDateTime endTime) {

        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException(
                    "Start time and end time are required");
        }

        if (startTime.isAfter(endTime)) {
            throw new IllegalArgumentException(
                    "Start time cannot be after end time");
        }

        return specimenEventRepository
                .findByEventTimeBetweenOrderByEventTimeAsc(
                        startTime, endTime);
    }

    /**
     * 获取样本完整流转轨迹
     */
    @Transactional(readOnly = true)
    public List<SpecimenEvent> getSpecimenTrajectory(
            Long specimenId) {

        if (!specimenRepository.existsById(specimenId)) {
            throw new EntityNotFoundException(
                    "Specimen not found: " + specimenId);
        }

        return specimenEventRepository
                .findBySpecimenIdOrderByEventTimeAsc(specimenId);
    }
}
