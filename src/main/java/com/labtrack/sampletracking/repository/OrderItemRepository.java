
package com.labtrack.sampletracking.repository;

import com.labtrack.sampletracking.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository interface for OrderItem database operations.
 * Provides basic CRUD operations and custom query methods
 * for managing test order items.
 */
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    /**
     * Find all order items associated with a specific test order.
     *
     * @param orderId The ID of the test order
     * @return List of order items associated with the specified order
     */
    List<OrderItem> findByOrderId(Long orderId);

    List<OrderItem> findByOrderIdInOrderByIdAsc(List<Long> orderIds);

    /**
     * Find all order items associated with a specific test item.
     *
     * @param testItemId The ID of the test item
     * @return List of order items associated with the specified test item
     */
    List<OrderItem> findByTestItemId(Long testItemId);

}
