
package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.dto.response.AlertResponse;
import com.labtrack.sampletracking.model.Alert;
import com.labtrack.sampletracking.model.Specimen;
import com.labtrack.sampletracking.repository.AlertRepository;
import com.labtrack.sampletracking.repository.SpecimenRepository;
import com.labtrack.sampletracking.util.ConvertUtil;
import com.labtrack.sampletracking.util.NumberGenerator;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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
            SpecimenRepository specimenRepository) {

        this.alertRepository = alertRepository;
        this.specimenRepository = specimenRepository;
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

        if (specimen == null || specimen.getId() == null) {
            throw new IllegalArgumentException(
                    "Specimen cannot be null or unsaved.");
        }

        if (!TRANSPORT_TIMEOUT.equals(alertType)
                && !SHELF_LIFE_EXPIRED.equals(alertType)) {

            throw new IllegalArgumentException(
                    "Unsupported alert type: " + alertType);
        }

        // Avoid creating duplicate active alerts.
        if (hasActiveAlert(specimen.getId(), alertType)) {

            Alert existingAlert = alertRepository
                    .findBySpecimenId(specimen.getId())
                    .stream()
                    .filter(alert ->
                            alertType.equals(alert.getAlertType())
                                    && ACTIVE_ALERT_STATUSES.contains(
                                            alert.getAlertStatus()))
                    .findFirst()
                    .orElseThrow();

            return convertUtil.convertToAlertResponse(existingAlert);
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

            if (specimen.getCollectedAt() == null) {
                continue;
            }

            long elapsedMinutes = Duration.between(
                    specimen.getCollectedAt(),
                    now
            ).toMinutes();

            if (elapsedMinutes >= transportTimeoutMinutes) {

                createAlert(
                        specimen,
                        TRANSPORT_TIMEOUT,
                        BigDecimal.valueOf(transportTimeoutMinutes),
                        BigDecimal.valueOf(elapsedMinutes)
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
                specimenRepository.findByExpireAtBefore(now);

        for (Specimen specimen : specimens) {

            createAlert(
                    specimen,
                    SHELF_LIFE_EXPIRED,
                    null,
                    null
            );
        }
    }

    /**
     * Scan all specimens for supported alert conditions.
     */
    @Transactional
    public void scanAllSpecimens() {

        checkTransportTimeout();
        checkShelfLifeExpired();
    }

    /**
     * Check whether an active alert already exists.
     *
     * @param specimenId specimen ID
     * @param alertType alert type
     * @return true if an active alert exists
     */
    private boolean hasActiveAlert(
            Long specimenId,
            String alertType) {

        return alertRepository.findBySpecimenId(specimenId)
                .stream()
                .anyMatch(alert ->
                        alertType.equals(alert.getAlertType())
                                && ACTIVE_ALERT_STATUSES.contains(
                                        alert.getAlertStatus()));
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
                        new EntityNotFoundException(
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
                        new EntityNotFoundException(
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
