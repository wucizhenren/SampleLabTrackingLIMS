
package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.Exceptions.AlertNotFoundException;
import com.labtrack.sampletracking.dto.response.AlertResponse;
import com.labtrack.sampletracking.model.Alert;
import com.labtrack.sampletracking.model.Specimen;
import com.labtrack.sampletracking.model.SpecimenEvent;
import com.labtrack.sampletracking.repository.AlertRepository;
import com.labtrack.sampletracking.repository.SpecimenEventRepository;
import com.labtrack.sampletracking.repository.SpecimenRepository;
import com.labtrack.sampletracking.util.ConvertUtil;
import com.labtrack.sampletracking.util.NumberGenerator;

import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Service layer for specimen alert operations.
 *
 * Responsible for:
 * 1. Creating specimen alerts.
 * 2. Checking transport timeout.
 * 3. Checking shelf-life expiration.
 * 4. Querying and updating alerts.
 *
 * Only TRANSPORT_TIMEOUT and SHELF_LIFE_EXPIRED
 * are handled by this service.
 */
@Service
public class AlertService {

    private final AlertRepository alertRepository;
    private final SpecimenRepository specimenRepository;
    private final SpecimenEventRepository specimenEventRepository;
    private final ConvertUtil convertUtil;

    /**
     * Supported alert types.
     */
    private static final String TRANSPORT_TIMEOUT =
            "TRANSPORT_TIMEOUT";

    private static final String SHELF_LIFE_EXPIRED =
            "SHELF_LIFE_EXPIRED";

    /**
     * Supported alert processing statuses.
     */
    private static final Set<String> VALID_ALERT_STATUSES = Set.of(
            "PENDING",
            "PROCESSING",
            "RESOLVED",
            "IGNORED"
    );

    /**
     * Active alert statuses.
     *
     * Prevents repeated creation of the same unresolved alert.
     */
    private static final Set<String> ACTIVE_ALERT_STATUSES = Set.of(
            "PENDING",
            "PROCESSING"
    );

    /**
     * Transport timeout threshold in minutes.
     * Default value is 30 minutes.
     */
    @Value("${alert.transport-timeout-minutes:30}")
    private long transportTimeoutMinutes;

    /**
     * Constructor injection.
     */
    public AlertService(
            AlertRepository alertRepository,
            SpecimenRepository specimenRepository,
            SpecimenEventRepository specimenEventRepository) {

        this.alertRepository = alertRepository;
        this.specimenRepository = specimenRepository;
        this.specimenEventRepository = specimenEventRepository;
        this.convertUtil = new ConvertUtil();
    }

    /**
     * Create a new alert.
     *
     * @param specimen specimen associated with the alert
     * @param alertType alert type
     * @param thresholdValue alert threshold
     * @param actualValue actual detected value
     * @return created AlertResponse
     */
    @Transactional
    public AlertResponse createAlert(
            Specimen specimen,
            String alertType,
            BigDecimal thresholdValue,
            BigDecimal actualValue) {
        return createAlert(specimen, alertType, thresholdValue, actualValue, null);
    }

    private AlertResponse createAlert(
            Specimen specimen, String alertType, BigDecimal thresholdValue, BigDecimal actualValue,
            LocalDateTime incidentStartedAt) {

        if (specimen == null || specimen.getId() == null) {
            throw new IllegalArgumentException(
                    "Specimen cannot be null or unsaved.");
        }

        if (!TRANSPORT_TIMEOUT.equals(alertType)
                && !SHELF_LIFE_EXPIRED.equals(alertType)) {

            throw new IllegalArgumentException(
                    "Unsupported alert type: " + alertType);
        }

        Optional<Alert> existing = alertRepository
                .findBySpecimenIdAndAlertTypeOrderByAlertTimeDescIdDesc(specimen.getId(), alertType)
                .stream()
                .filter(alert -> ACTIVE_ALERT_STATUSES.contains(alert.getAlertStatus())
                        || (incidentStartedAt != null && !alert.getAlertTime().isBefore(incidentStartedAt)))
                .findFirst();
        if (existing.isPresent()) {
            return convertUtil.convertToAlertResponse(existing.get());
        }

        Alert alert = new Alert();

        alert.setAlertNo(NumberGenerator.generateAlertNo());
        alert.setSpecimenId(specimen.getId());
        alert.setAlertType(alertType);
        alert.setAlertTime(LocalDateTime.now());
        alert.setAlertStatus("PENDING");
        alert.setThresholdValue(thresholdValue);
        alert.setActualValue(actualValue);

        alert.setDescription(
                generateAlertDescription(
                        alertType,
                        specimen,
                        thresholdValue,
                        actualValue
                )
        );

        Alert savedAlert = alertRepository.save(alert);

        return convertUtil.convertToAlertResponse(savedAlert);
    }

    /**
     * Check specimens for transport timeout.
     *
     * Only specimens whose current status is IN_TRANSIT
     * are checked.
     */
    @Transactional
    public void checkTransportTimeout() {

        LocalDateTime now = LocalDateTime.now();

        List<Specimen> specimens =
                specimenRepository.findByCurrentStatus("IN_TRANSIT");

        for (Specimen specimen : specimens) {

            LocalDateTime transportStartedAt = specimenEventRepository
                    .findFirstBySpecimenIdAndEventTypeAndToStatusOrderByEventTimeDescIdDesc(
                            specimen.getId(), SpecimenEventService.STATUS_CHANGED, "IN_TRANSIT")
                    .map(SpecimenEvent::getEventTime)
                    .orElse(specimen.getCollectedAt());

            long elapsedMinutes = Duration.between(transportStartedAt, now).toMinutes();

            if (elapsedMinutes >= transportTimeoutMinutes) {

                createAlert(
                        specimen,
                        TRANSPORT_TIMEOUT,
                        BigDecimal.valueOf(transportTimeoutMinutes),
                        BigDecimal.valueOf(elapsedMinutes),
                        transportStartedAt
                );
            }
        }
    }

    /**
     * Check specimens for shelf-life expiration.
     */
    @Transactional
    public void checkShelfLifeExpired() {

        LocalDateTime now = LocalDateTime.now();

        List<Specimen> specimens =
                specimenRepository.findByExpireAtLessThanEqualAndCurrentStatusNotIn(
                        now, Set.of("DISPOSED", "CANCELLED"));

        for (Specimen specimen : specimens) {

            createAlert(
                    specimen,
                    SHELF_LIFE_EXPIRED,
                    null,
                    null,
                    specimen.getExpireAt()
            );
        }
    }

    /**
     * Scan all specimens for supported alert conditions.
     */
    @Scheduled(fixedDelayString = "${alert.scan-interval-ms:60000}")
    @Transactional
    public void scanAllSpecimens() {

        checkTransportTimeout();
        checkShelfLifeExpired();
    }

    /**
     * Get an alert by its ID.
     *
     * @param id alert ID
     * @return AlertResponse
     */
    @Transactional(readOnly = true)
    public AlertResponse getAlertById(Long id) {

        Alert alert = alertRepository.findById(id)
                .orElseThrow(() ->
                        new AlertNotFoundException(
                                "Alert not found with ID: " + id));

        return convertUtil.convertToAlertResponse(alert);
    }

    /**
     * Get all alerts associated with a specimen.
     *
     * @param specimenId specimen ID
     * @return list of AlertResponse
     */
    @Transactional(readOnly = true)
    public List<AlertResponse> getAlertsBySpecimen(
            Long specimenId) {

        List<Alert> alerts =
                alertRepository.findBySpecimenId(specimenId);

        return convertUtil.convertToAlertResponse(alerts);
    }

    @Transactional(readOnly = true)
    public List<AlertResponse> listAlerts(Long specimenId, String alertStatus, String alertType) {
        Set<String> statuses = new HashSet<>();
        if (alertStatus != null) {
            statuses.add(alertStatus);
            if ("ACTIVE".equals(alertStatus)) {
                statuses.addAll(ACTIVE_ALERT_STATUSES);
            }
        }

        Specification<Alert> filters = (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (specimenId != null) {
                predicates.add(builder.equal(root.get("specimenId"), specimenId));
            }
            if (!statuses.isEmpty()) {
                predicates.add(root.get("alertStatus").in(statuses));
            }
            if (alertType != null) {
                predicates.add(builder.equal(root.get("alertType"), alertType));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
        return convertUtil.convertToAlertResponse(alertRepository.findAll(filters, Sort.by("id")));
    }

    /**
     * Update alert processing status.
     *
     * @param id alert ID
     * @param newStatus new processing status
     * @return updated AlertResponse
     */
    @Transactional
    public AlertResponse updateAlertStatus(
            Long id,
            String newStatus) {

        if (newStatus == null
                || !VALID_ALERT_STATUSES.contains(newStatus)) {

            throw new IllegalArgumentException(
                    "Invalid alert status: " + newStatus);
        }

        Alert alert = alertRepository.findById(id)
                .orElseThrow(() ->
                        new AlertNotFoundException(
                                "Alert not found with ID: " + id));

        alert.setAlertStatus(newStatus);

        Alert updatedAlert = alertRepository.save(alert);

        return convertUtil.convertToAlertResponse(updatedAlert);
    }

    /**
     * Generate a readable alert description.
     *
     * @param alertType alert type
     * @param specimen associated specimen
     * @param thresholdValue threshold value
     * @param actualValue actual detected value
     * @return alert description
     */
    public String generateAlertDescription(
            String alertType,
            Specimen specimen,
            BigDecimal thresholdValue,
            BigDecimal actualValue) {
        if (specimen == null) {
            throw new IllegalArgumentException(
                    "Specimen cannot be null.");
        }

        String specimenNo = specimen.getSpecimenNo();

        if (TRANSPORT_TIMEOUT.equals(alertType)) {

            return String.format(
                    "Specimen %s transport timeout. "
                            + "Threshold: %s minutes, "
                            + "actual elapsed time: %s minutes.",
                    specimenNo,
                    thresholdValue,
                    actualValue
            );
        }

        if (SHELF_LIFE_EXPIRED.equals(alertType)) {

            return String.format(
                    "Specimen %s has exceeded its shelf-life expiration time.",
                    specimenNo
            );
        }

        return "Unknown specimen alert.";
    }
}
