
package com.labtrack.sampletracking.repository;

import com.labtrack.sampletracking.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository interface for Doctor database operations.
 * Provides basic CRUD operations and custom query methods
 * for managing doctor information.
 */
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    /**
     * Find a doctor by doctor number.
     *
     * @param doctorNo The unique doctor number
     * @return The doctor matching the specified doctor number
     */
    Doctor findByDoctorNo(String doctorNo);

    /**
     * Find doctors by doctor name.
     *
     * @param doctorName The doctor name
     * @return List of doctors matching the specified name
     */
    List<Doctor> findByDoctorName(String doctorName);

}
