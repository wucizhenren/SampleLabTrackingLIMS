
package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.Exceptions.SpecimenNotFoundException;
import com.labtrack.sampletracking.dto.response.SpecimenEventResponse;
import com.labtrack.sampletracking.dto.response.SpecimenTrajectoryResponse;
import com.labtrack.sampletracking.model.Specimen;
import com.labtrack.sampletracking.model.SpecimenEvent;
import com.labtrack.sampletracking.repository.SpecimenEventRepository;
import com.labtrack.sampletracking.repository.SpecimenRepository;
import com.labtrack.sampletracking.util.ConvertUtil;
import com.labtrack.sampletracking.util.NumberGenerator;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class SpecimenEventService {

    public static final String STATUS_CHANGED = "STATUS_CHANGED";

    private final SpecimenEventRepository specimenEventRepository;
    private final SpecimenRepository specimenRepository;
    private final SceneNodeService sceneNodeService;
    private final ConvertUtil convertUtil;

    public SpecimenEventService(
            SpecimenEventRepository specimenEventRepository,
            SpecimenRepository specimenRepository,
            SceneNodeService sceneNodeService) {

        this.specimenEventRepository = specimenEventRepository;
        this.specimenRepository = specimenRepository;
        this.sceneNodeService = sceneNodeService;
        this.convertUtil = new ConvertUtil();
    }

    /**
     * 记录样本流转事件。
     */
    public SpecimenEventResponse recordEvent(
            Long specimenId,
            String eventType,
            String fromStatus,
            String toStatus,
            Long operatorId,
            LocalDateTime eventTime,
            String location,
            String description,
            String extraData) {
        return recordEvent(specimenId, eventType, fromStatus, toStatus, operatorId, eventTime,
                location, description, extraData, null, null);
    }

    public SpecimenEventResponse recordEvent(
            Long specimenId,
            String eventType,
            String fromStatus,
            String toStatus,
            Long operatorId,
            LocalDateTime eventTime,
            String location,
            String description,
            String extraData,
            Long fromNodeId,
            Long toNodeId) {

        // Check whether the specimen exists.
        if (!specimenRepository.existsById(specimenId)) {
            throw new SpecimenNotFoundException(
                    "Specimen not found with ID: " + specimenId);
        }

        sceneNodeService.validateReference(fromNodeId);
        sceneNodeService.validateReference(toNodeId);

        SpecimenEvent event = new SpecimenEvent();

        event.setEventNo(NumberGenerator.generateEventNo());
        event.setSpecimenId(specimenId);
        event.setEventType(eventType);
        event.setFromStatus(fromStatus);
        event.setToStatus(toStatus);
        event.setOperatorId(operatorId);
        event.setEventTime(
                eventTime != null ? eventTime : LocalDateTime.now());
        event.setLocation(location);
        event.setFromNodeId(fromNodeId);
        event.setToNodeId(toNodeId);
        event.setDescription(description);
        event.setExtraData(extraData);

        SpecimenEvent savedEvent =
                specimenEventRepository.save(event);

        return convertUtil.convertToEventResponse(savedEvent);
    }

    /**
     * 根据 ID 查询事件。
     */
    @NotNull
    @Transactional(readOnly = true)
    public SpecimenEventResponse getEventById(Long eventId) {

        SpecimenEvent event = specimenEventRepository.findById(eventId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Specimen event not found with ID: " + eventId));

        return convertUtil.convertToEventResponse(event);
    }

    /**
     * 查询指定样本的全部流转事件。
     */
    @Transactional(readOnly = true)
    public List<SpecimenEventResponse> getEventsBySpecimenId(
            Long specimenId) {

        if (!specimenRepository.existsById(specimenId)) {
            throw new SpecimenNotFoundException(
                    "Specimen not found with ID: " + specimenId);
        }

        List<SpecimenEvent> events =
                specimenEventRepository
                        .findBySpecimenIdOrderByEventTimeAscIdAsc(specimenId);

        return convertUtil.convertToEventResponse(events);
    }

    /**
     * 根据事件类型查询事件。
     */
    @Transactional(readOnly = true)
    public List<SpecimenEventResponse> getEventsByType(
            String eventType) {

        List<SpecimenEvent> events =
                specimenEventRepository.findByEventType(eventType);

        return convertUtil.convertToEventResponse(events);
    }

    /**
     * 根据时间范围查询事件。
     */
    @Transactional(readOnly = true)
    public List<SpecimenEventResponse> getEventsByTimeRange(
            LocalDateTime startTime,
            LocalDateTime endTime) {

        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException(
                    "Start time and end time cannot be null");
        }

        if (startTime.isAfter(endTime)) {
            throw new IllegalArgumentException(
                    "Start time cannot be after end time");
        }

        List<SpecimenEvent> events = specimenEventRepository.findAll()
                .stream()
                .filter(event ->
                        !event.getEventTime().isBefore(startTime)
                                && !event.getEventTime().isAfter(endTime))
                .collect(Collectors.toList());

        return convertUtil.convertToEventResponse(events);
    }

    /**
     * 查询指定样本的完整流转轨迹。
     */
    @Transactional(readOnly = true)
    public SpecimenTrajectoryResponse getSpecimenTrajectory(
            Long specimenId) {

        Specimen specimen = specimenRepository.findById(specimenId)
                .orElseThrow(() -> new SpecimenNotFoundException(
                        "Specimen not found with ID: " + specimenId));

        List<SpecimenEvent> events =
                specimenEventRepository
                        .findBySpecimenIdOrderByEventTimeAscIdAsc(specimenId);

        SpecimenTrajectoryResponse response =
                new SpecimenTrajectoryResponse();

        response.setSpecimenId(specimen.getId());
        response.setSpecimenNo(specimen.getSpecimenNo());
        response.setSpecimenType(specimen.getSpecimenType());
        response.setCurrentStatus(specimen.getCurrentStatus());
        response.setCurrentNodeId(specimen.getCurrentNodeId());
        response.setCollectedAt(specimen.getCollectedAt());
        response.setCreatedAt(specimen.getCreatedAt());
        response.setEvents(
                convertUtil.convertToEventResponse(events));

        return response;
    }
}
