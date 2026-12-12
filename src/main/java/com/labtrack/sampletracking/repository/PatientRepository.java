
package com.labtrack.sampletracking.repository;

import com.labtrack.sampletracking.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository interface for Patient database operations.
 * Provides basic CRUD operations and custom query methods
 * for managing patient information.
 */
public interface PatientRepository extends JpaRepository<Patient, Long> {

    /**
     * Find a patient by patient number.
     *
     * @param patientNo The unique patient number
     * @return The patient matching the specified patient number
     */
    Patient findByPatientNo(String patientNo);

    /**
     * Find patients by patient name.
     *
     * @param patientName The patient name
     * @return List of patients matching the specified name
     */
    List<Patient> findByPatientName(String patientName);

}
