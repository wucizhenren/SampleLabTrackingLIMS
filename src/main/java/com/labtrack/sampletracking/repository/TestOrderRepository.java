
package com.labtrack.sampletracking.repository;

import com.labtrack.sampletracking.model.TestOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository interface for TestOrder database operations.
 * Provides basic CRUD operations and custom query methods
 * for managing test order information.
 */
public interface TestOrderRepository extends JpaRepository<TestOrder, Long> {

    /**
     * Find a test order by order number.
     *
     * @param orderNo The unique order number
     * @return The test order matching the specified order number
     */
    TestOrder findByOrderNo(String orderNo);

    /**
     * Find all test orders associated with a specific patient.
     *
     * @param patientId The ID of the patient
     * @return List of test orders associated with the specified patient
     */
    List<TestOrder> findByPatientId(Long patientId);

    /**
     * Find all test orders created by a specific doctor.
     *
     * @param doctorId The ID of the doctor
     * @return List of test orders associated with the specified doctor
     */
    List<TestOrder> findByDoctorId(Long doctorId);

    /**
     * Find all test orders by their status.
     *
     * @param status The status of the test order
     * @return List of test orders matching the specified status
     */
    List<TestOrder> findByStatus(String status);

}
