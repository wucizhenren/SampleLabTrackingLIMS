
package com.labtrack.sampletracking.repository;

import com.labtrack.sampletracking.model.Specimen;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Repository interface for Specimen database operations.
 * Provides basic CRUD operations and custom query methods
 * for managing specimen information.
 */
public interface SpecimenRepository extends JpaRepository<Specimen, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Specimen s where s.id = :id")
    Optional<Specimen> findByIdForUpdate(@Param("id") Long id);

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

    List<Specimen> findByExpireAtLessThanEqualAndCurrentStatusNotIn(
            LocalDateTime expireAt, Set<String> excludedStatuses);

}
