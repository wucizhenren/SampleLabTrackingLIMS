
package com.labtrack.sampletracking.repository;

import com.labtrack.sampletracking.model.Need;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

/**
 * Repository interface for Need database operations.
 * Provides basic CRUD operations and custom query methods
 * for managing sample unavailable processing needs.
 */
public interface NeedRepository extends JpaRepository<Need, Long>, JpaSpecificationExecutor<Need> {

    /**
     * Find all needs associated with a specific specimen.
     *
     * @param specimenId The ID of the specimen
     * @return List of needs associated with the specimen
     */
    List<Need> findBySpecimenId(Long specimenId);

    /**
     * Find all needs with a specific processing status.
     *
     * @param needStatus The processing status
     * @return List of needs matching the specified status
     */
    List<Need> findByNeedStatus(String needStatus);

    /**
     * Find all needs with a specific unavailable reason type.
     *
     * @param reasonType The reason type
     * @return List of needs matching the specified reason type
     */
    List<Need> findByReasonType(String reasonType);

}
