
package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.Exceptions.AlertNotFoundException;
import com.labtrack.sampletracking.model.Alert;
import com.labtrack.sampletracking.model.Specimen;
import com.labtrack.sampletracking.repository.AlertRepository;
import com.labtrack.sampletracking.repository.SpecimenRepository;
import com.labtrack.sampletracking.util.NumberGenerator;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Alert service.
 *
 * Responsible for:
 * 1. Creating specimen alerts.
 * 2. Detecting transport timeout.
 * 3. Detecting shelf-life expiration.
 * 4. Preventing duplicate active alerts.
 * 5. Querying and updating alerts.
 */
@Service
@Transactional
public class AlertService {

    private final AlertRepository alertRepository;
    private final SpecimenRepository specimenRepository;
    private final NumberGenerator numberGenerator;

    private static final String TRANSPORT_TIMEOUT =
            "TRANSPORT_TIMEOUT";

    private static final String SHELF_LIFE_EXPIRED =
            "SHELF_LIFE_EXPIRED";

    private static final String PENDING = "PENDING";
    private static final String PROCESSING = "PROCESSING";
    private static final String RESOLVED = "RESOLVED";
    private static final String IGNORED = "IGNORED";

    private static final Set<String> VALID_ALERT_STATUSES =
            Set.of(PENDING, PROCESSING, RESOLVED, IGNORED);

    private static final Set<String> ACTIVE_ALERT_STATUSES =
            Set.of(PENDING, PROCESSING);

    /**
     * Transport timeout threshold in minutes.
     */
    @Value("${alert.transport-timeout-minutes:30}")
    private long transportTimeoutMinutes;

    public AlertService(
            AlertRepository alertRepository,
            SpecimenRepository specimenRepository,
            NumberGenerator numberGenerator) {

        this.alertRepository = alertRepository;
        this.specimenRepository = specimenRepository;
        this.numberGenerator = numberGenerator;
    }

    /**
     * Create a new alert.
     *
     * Duplicate active alerts of the same type
     * will not be created for the same specimen.
     */
    public Alert createAlert(
            Specimen specimen,
            String alertType,
            BigDecimal thresholdValue,
            BigDecimal actualValue) {

        if (specimen == null) {
            throw new IllegalArgumentException(
                    "Specimen cannot be null.");
        }

        if (!TRANSPORT_TIMEOUT.equals(alertType)
                && !SHELF_LIFE_EXPIRED.equals(alertType)) {
            throw new IllegalArgumentException(
                    "Unsupported alert type: " + alertType);
        }

        if (hasActiveAlert(specimen.getId(), alertType)) {
            return alertRepository.findBySpecimenId(
                    specimen.getId()
            ).stream()
                    .filter(alert ->
                            alertType.equals(alert.getAlertType())
                                    && ACTIVE_ALERT_STATUSES.contains(
                                            alert.getAlertStatus()))
                    .findFirst()
                    .orElseThrow();
        }

        Alert alert = new Alert();

        alert.setAlertNo(numberGenerator.generateAlertNo());
        alert.setSpecimen(specimen);
        alert.setAlertType(alertType);
        alert.setAlertTime(LocalDateTime.now());
        alert.setAlertStatus(PENDING);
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

        return alertRepository.save(alert);
    }

    /**
     * Check specimens for transport timeout.
     *
     * Only specimens currently in transit are checked.
     */
    public void checkTransportTimeout() {

        LocalDateTime now = LocalDateTime.now();

        List<Specimen> specimens = specimenRepository.findAll();

        for (Specimen specimen : specimens) {

            if (!"IN_TRANSIT".equals(
                    specimen.getCurrentStatus())) {
                continue;
            }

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
    public void checkShelfLifeExpired() {

        LocalDateTime now = LocalDateTime.now();

        List<Specimen> specimens = specimenRepository.findAll();

        for (Specimen specimen : specimens) {

            if (specimen.getExpireAt() == null) {
                continue;
            }

            if (!specimen.getExpireAt().isAfter(now)) {

                createAlert(
                        specimen,
                        SHELF_LIFE_EXPIRED,
                        null,
                        null
                );
            }
        }
    }

    /**
     * Execute all alert scanning operations.
     */
    public void scanAllSpecimens() {

        checkTransportTimeout();
        checkShelfLifeExpired();
    }

    /**
     * Check whether an active alert already exists.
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
     */
    @Transactional(readOnly = true)
    public Alert getAlertById(Long id) {

        return alertRepository.findById(id)
                .orElseThrow(() ->
                        new AlertNotFoundException(id));
    }

    /**
     * Get all alerts belonging to a specimen.
     */
    @Transactional(readOnly = true)
    public List<Alert> getAlertsBySpecimen(Long specimenId) {

        return alertRepository.findBySpecimenId(specimenId);
    }

    /**
     * Update alert processing status.
     */
    public Alert updateAlertStatus(
            Long id,
            String newStatus) {

        if (newStatus == null
                || !VALID_ALERT_STATUSES.contains(newStatus)) {
            throw new IllegalArgumentException(
                    "Invalid alert status: " + newStatus);
        }

        Alert alert = getAlertById(id);

        alert.setAlertStatus(newStatus);

        return alertRepository.save(alert);
    }

    /**
     * Generate a readable alert description.
     */
    public String generateAlertDescription(
            String alertType,
            Specimen specimen,
            BigDecimal thresholdValue,
            BigDecimal actualValue) {

        String specimenNo = specimen.getSpecimenNo();

        if (TRANSPORT_TIMEOUT.equals(alertType)) {

            return String.format(
                    "Specimen %s transport timeout. "
                            + "Threshold: %s minutes, actual elapsed time: %s minutes.",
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
