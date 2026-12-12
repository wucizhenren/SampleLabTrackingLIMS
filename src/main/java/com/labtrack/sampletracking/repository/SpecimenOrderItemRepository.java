
package com.labtrack.sampletracking.repository;

import com.labtrack.sampletracking.model.SpecimenOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository interface for SpecimenOrderItem database operations.
 * Provides basic CRUD operations and custom query methods
 * for managing specimen and order item relationships.
 */
public interface SpecimenOrderItemRepository extends JpaRepository<SpecimenOrderItem, Long> {

    /**
     * Find all order item relationships associated with a specific specimen.
     *
     * @param specimenId The ID of the specimen
     * @return List of relationships associated with the specified specimen
     */
    List<SpecimenOrderItem> findBySpecimenId(Long specimenId);

    /**
     * Find all specimen relationships associated with a specific order item.
     *
     * @param orderItemId The ID of the order item
     * @return List of relationships associated with the specified order item
     */
    List<SpecimenOrderItem> findByOrderItemId(Long orderItemId);

}
