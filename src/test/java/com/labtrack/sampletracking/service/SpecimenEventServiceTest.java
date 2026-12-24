package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.Exceptions.SpecimenNotFoundException;
import com.labtrack.sampletracking.dto.response.SpecimenEventResponse;
import com.labtrack.sampletracking.dto.response.SpecimenTrajectoryResponse;
import com.labtrack.sampletracking.model.Specimen;
import com.labtrack.sampletracking.model.SpecimenEvent;
import com.labtrack.sampletracking.repository.SpecimenEventRepository;
import com.labtrack.sampletracking.repository.SpecimenRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SpecimenEventServiceTest {
    private static final LocalDateTime RECEIVED_AT = LocalDateTime.of(2025, 6, 1, 10, 0);

    @Mock private SpecimenEventRepository events;
    @Mock private SpecimenRepository specimens;
    @Mock private SceneNodeService sceneNodes;
    @InjectMocks private SpecimenEventService service;

    @Test
    void recordsEventDataAndAssignsBusinessNumber() {
        when(specimens.existsById(8L)).thenReturn(true);
        when(events.save(any(SpecimenEvent.class))).then(returnsFirstArg());

        SpecimenEventResponse result = service.recordEvent(8L, "STATUS_CHANGED", "IN_TRANSIT",
                "RECEIVED", 4L, RECEIVED_AT, "Lab", "Received", "{\"lane\":2}");

        assertThat(result.getEventNo()).startsWith("EV");
        assertThat(result.getSpecimenId()).isEqualTo(8L);
        assertThat(result.getToStatus()).isEqualTo("RECEIVED");
        assertThat(result.getEventTime()).isEqualTo(RECEIVED_AT);
        assertThat(result.getOperatorId()).isEqualTo(4L);
        assertThat(result.getExtraData()).containsEntry("lane", 2);
    }

    @Test
    void eventCannotBeAddedToMissingSpecimen() {
        assertThatThrownBy(() -> service.recordEvent(8L, "NOTE", null, null,
                4L, RECEIVED_AT, null, null, null)).isInstanceOf(SpecimenNotFoundException.class);
        verifyNoInteractions(events);
    }

    @Test
    void trajectoryCombinesSpecimenAndOrderedEvents() {
        Specimen specimen = new Specimen();
        specimen.setId(8L);
        specimen.setSpecimenNo("SP-8");
        specimen.setCurrentStatus("RECEIVED");
        when(specimens.findById(8L)).thenReturn(Optional.of(specimen));
        when(events.findBySpecimenIdOrderByEventTimeAscIdAsc(8L))
                .thenReturn(List.of(event(1L, RECEIVED_AT.minusMinutes(5)), event(2L, RECEIVED_AT)));

        SpecimenTrajectoryResponse trajectory = service.getSpecimenTrajectory(8L);

        assertThat(trajectory.getSpecimenNo()).isEqualTo("SP-8");
        assertThat(trajectory.getCurrentStatus()).isEqualTo("RECEIVED");
        assertThat(trajectory.getEvents()).extracting(SpecimenEventResponse::getId).containsExactly(1L, 2L);
    }

    @Test
    void timeFilterIncludesBothBoundariesAndRejectsReversedRange() {
        LocalDateTime start = RECEIVED_AT.minusMinutes(1);
        when(events.findAll()).thenReturn(List.of(event(1L, start.minusSeconds(1)),
                event(2L, start), event(3L, RECEIVED_AT), event(4L, RECEIVED_AT.plusSeconds(1))));

        assertThat(service.getEventsByTimeRange(start, RECEIVED_AT))
                .extracting(SpecimenEventResponse::getId).containsExactly(2L, 3L);
        assertThatThrownBy(() -> service.getEventsByTimeRange(RECEIVED_AT, start))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private SpecimenEvent event(long id, LocalDateTime time) {
        SpecimenEvent event = new SpecimenEvent();
        event.setId(id);
        event.setEventTime(time);
        return event;
    }
}
