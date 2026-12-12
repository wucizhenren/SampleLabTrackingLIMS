
package com.labtrack.sampletracking.repository;

import com.labtrack.sampletracking.model.OperatorUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository interface for OperatorUser database operations.
 * Provides basic CRUD operations and custom query methods
 * for managing operator information.
 */
public interface OperatorRepository extends JpaRepository<OperatorUser, Long> {

    /**
     * Find an operator by operator number.
     *
     * @param operatorNo The unique operator number
     * @return The operator matching the specified operator number
     */
    OperatorUser findByOperatorNo(String operatorNo);

    /**
     * Find operators by operator name.
     *
     * @param operatorName The operator name
     * @return List of operators matching the specified name
     */
    List<OperatorUser> findByOperatorName(String operatorName);

}
