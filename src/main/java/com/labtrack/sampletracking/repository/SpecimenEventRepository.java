
package com.labtrack.sampletracking.repository;

import com.labtrack.sampletracking.model.SpecimenEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for SpecimenEvent database operations.
 * Provides basic CRUD operations and custom query methods
 * for managing specimen lifecycle events.
 */
public interface SpecimenEventRepository extends JpaRepository<SpecimenEvent, Long> {

    /**
     * Find all events associated with a specific specimen,
     * ordered by event time in ascending order.
     *
     * @param specimenId The ID of the specimen
     * @return List of specimen events ordered by event time
     */
    List<SpecimenEvent> findBySpecimenIdOrderByEventTimeAscIdAsc(Long specimenId);

    Optional<SpecimenEvent> findFirstBySpecimenIdAndEventTypeAndToStatusOrderByEventTimeDescIdDesc(
            Long specimenId, String eventType, String toStatus);

    /**
     * Find events by event type.
     *
     * @param eventType The type of the event
     * @return List of events matching the specified event type
     */
    List<SpecimenEvent> findByEventType(String eventType);

}
