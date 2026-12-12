
package com.labtrack.sampletracking.repository;

import com.labtrack.sampletracking.model.TestItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository interface for TestItem database operations.
 * Provides basic CRUD operations and custom query methods
 * for managing test item information.
 */
public interface TestItemRepository extends JpaRepository<TestItem, Long> {

    /**
     * Find a test item by item code.
     *
     * @param itemCode The unique test item code
     * @return The test item matching the specified code
     */
    TestItem findByItemCode(String itemCode);

    /**
     * Find test items by item name.
     *
     * @param itemName The test item name
     * @return List of test items matching the specified name
     */
    List<TestItem> findByItemName(String itemName);

    /**
     * Find test items by specimen type.
     *
     * @param specimenType The default specimen type
     * @return List of test items matching the specified specimen type
     */
    List<TestItem> findBySpecimenType(String specimenType);

}
