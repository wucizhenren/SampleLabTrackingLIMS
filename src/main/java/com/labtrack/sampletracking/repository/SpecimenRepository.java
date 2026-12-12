
package com.labtrack.sampletracking.repository;

import com.labtrack.sampletracking.model.Specimen;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Specimen database operations.
 * Provides basic CRUD operations and custom query methods
 * for managing specimen information.
 */
public interface SpecimenRepository extends JpaRepository<Specimen, Long> {

    /**
     * Find a specimen by specimen number.
     *
     * @param specimenNo The unique specimen number
     * @return The specimen matching the specified specimen number
     */
    Specimen findBySpecimenNo(String specimenNo);

    /**
     * Find all specimens associated with a specific patient.
     *
     * @param patientId The ID of the patient
     * @return List of specimens associated with the specified patient
     */
    List<Specimen> findByPatientId(Long patientId);

    /**
     * Find all specimens by their current lifecycle status.
     *
     * @param currentStatus The current status of the specimen
     * @return List of specimens matching the specified status
     */
    List<Specimen> findByCurrentStatus(String currentStatus);

    /**
     * Find all specimens whose expiration time is before the specified time.
     *
     * @param expireAt The expiration time threshold
     * @return List of specimens expiring before the specified time
     */
    List<Specimen> findByExpireAtBefore(LocalDateTime expireAt);

}
