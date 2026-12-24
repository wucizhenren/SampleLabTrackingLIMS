
package com.labtrack.sampletracking.repository;

import com.labtrack.sampletracking.model.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

/**
 * Repository interface for Alert database operations.
 * Provides basic CRUD operations and custom query methods
 * for managing sample alerts.
 */
public interface AlertRepository extends JpaRepository<Alert, Long>, JpaSpecificationExecutor<Alert> {

    /**
     * Find all alerts associated with a specific specimen.
     *
     * @param specimenId The ID of the specimen
     * @return List of alerts associated with the specimen
     */
    List<Alert> findBySpecimenId(Long specimenId);

    List<Alert> findBySpecimenIdAndAlertTypeOrderByAlertTimeDescIdDesc(Long specimenId, String alertType);

    /**
     * Find all alerts with a specific processing status.
     *
     * @param alertStatus The alert processing status
     * @return List of alerts matching the status
     */
    List<Alert> findByAlertStatus(String alertStatus);

    /**
     * Find all alerts of a specific type.
     *
     * @param alertType The type of alert
     * @return List of alerts matching the alert type
     */
    List<Alert> findByAlertType(String alertType);

}
