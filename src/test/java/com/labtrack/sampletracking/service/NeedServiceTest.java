package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.Exceptions.InvalidStateTransitionException;
import com.labtrack.sampletracking.Exceptions.NeedNotFoundException;
import com.labtrack.sampletracking.dto.request.NeedRequest;
import com.labtrack.sampletracking.dto.response.NeedResponse;
import com.labtrack.sampletracking.model.Alert;
import com.labtrack.sampletracking.model.Need;
import com.labtrack.sampletracking.model.SpecimenEvent;
import com.labtrack.sampletracking.repository.AlertRepository;
import com.labtrack.sampletracking.repository.NeedRepository;
import com.labtrack.sampletracking.repository.SpecimenEventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NeedServiceTest {
    @Mock private NeedRepository needs;
    @Mock private SpecimenEventRepository events;
    @Mock private AlertRepository alerts;
    @InjectMocks private NeedService service;

    @Test
    void manualRequestStartsInPendingSend() {
        NeedRequest request = new NeedRequest();
        request.setSpecimenId(8L);
        request.setReasonType("HEMOLYSIS");
        request.setTargetDepartment("Lab");
        when(needs.save(any(Need.class))).then(returnsFirstArg());

        NeedResponse result = service.createNeed(request);

        assertThat(result.getNeedNo()).startsWith("ND");
        assertThat(result.getNeedType()).isEqualTo("SAMPLE_UNAVAILABLE");
        assertThat(result.getNeedStatus()).isEqualTo("PENDING_SEND");
        assertThat(result.getReasonType()).isEqualTo("HEMOLYSIS");
        assertThat(result.getTargetDepartment()).isEqualTo("Lab");
    }

    @ParameterizedTest
    @ValueSource(strings = {"TRANSPORT_TIMEOUT", "SHELF_LIFE_EXPIRED"})
    void derivesReasonAndSpecimenFromSourceAlert(String alertType) {
        Alert alert = new Alert();
        alert.setId(12L);
        alert.setSpecimenId(8L);
        alert.setAlertType(alertType);
        alert.setDescription("Rule triggered");
        when(alerts.findById(12L)).thenReturn(Optional.of(alert));
        when(needs.save(any(Need.class))).then(returnsFirstArg());

        NeedResponse result = service.generateNeedFromAlert(12L);

        assertThat(result.getSpecimenId()).isEqualTo(8L);
        assertThat(result.getSourceAlertId()).isEqualTo(12L);
        assertThat(result.getReasonType()).isEqualTo(alertType);
        assertThat(result.getDescription()).isEqualTo("Rule triggered");
    }

    @Test
    void usesSourceEventAndValidatesReason() {
        SpecimenEvent event = new SpecimenEvent();
        event.setId(17L);
        event.setSpecimenId(8L);
        when(events.findById(17L)).thenReturn(Optional.of(event));
        when(needs.save(any(Need.class))).then(returnsFirstArg());

        NeedResponse result = service.generateNeedFromEvent(17L, "CLOT");
        assertThat(result.getSourceEventId()).isEqualTo(17L);
        assertThat(result.getReasonType()).isEqualTo("CLOT");
        assertThatThrownBy(() -> service.generateNeedFromEvent(17L, "UNKNOWN"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void sendReceiveAssignAndCompletePreserveTheHandlingResult() {
        Need need = existingNeed("PENDING_SEND");
        when(needs.save(need)).thenReturn(need);
        when(needs.findBySpecimenId(8L)).thenReturn(List.of(need));

        NeedResponse sent = service.sendNeed(9L);
        assertThat(sent.getNeedStatus()).isEqualTo("SENT");
        assertThat(sent.getSentAt()).isNotNull();
        assertThat(service.receiveNeed(9L).getNeedStatus()).isEqualTo("RECEIVED");
        NeedResponse assigned = service.assignHandler(9L, 4L);
        assertThat(assigned.getNeedStatus()).isEqualTo("PROCESSING");
        assertThat(assigned.getHandlerId()).isEqualTo(4L);
        NeedResponse completed = service.completeNeed(9L, "Replacement requested");
        assertThat(completed.getNeedStatus()).isEqualTo("COMPLETED");
        assertThat(completed.getHandleResult()).isEqualTo("Replacement requested");
        assertThat(completed.getHandledAt()).isNotNull();
        assertThat(service.getNeedsBySpecimen(8L)).extracting(NeedResponse::getId).containsExactly(9L);
    }

    @Test
    void genericStatusApiCannotSkipAssignmentOrSupplyCompletion() {
        Need need = existingNeed("RECEIVED");

        assertThatThrownBy(() -> service.updateNeedStatus(9L, "PROCESSING"))
                .isInstanceOf(InvalidStateTransitionException.class).hasMessageContaining("handler");
        assertThatThrownBy(() -> service.updateNeedStatus(9L, "COMPLETED"))
                .isInstanceOf(InvalidStateTransitionException.class).hasMessageContaining("completion API");
        assertThat(need.getNeedStatus()).isEqualTo("RECEIVED");
        verify(needs, never()).save(any(Need.class));
    }

    @Test
    void completionRequiresAResultWithinStorageLimit() {
        Need need = existingNeed("PROCESSING");
        need.setHandlerId(4L);

        assertThatThrownBy(() -> service.completeNeed(9L, " "))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("empty");
        assertThatThrownBy(() -> service.completeNeed(9L, "a".repeat(501)))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("500");
        assertThat(need.getNeedStatus()).isEqualTo("PROCESSING");
        verify(needs, never()).save(any(Need.class));
    }

    @Test
    void cancelledNeedCannotBeSentAndMissingNeedHasDomainException() {
        existingNeed("CANCELLED");

        assertThatThrownBy(() -> service.sendNeed(9L)).isInstanceOf(InvalidStateTransitionException.class);
        assertThatThrownBy(() -> service.getNeedById(99L)).isInstanceOf(NeedNotFoundException.class);
        verify(needs, never()).save(any(Need.class));
    }

    private Need existingNeed(String status) {
        Need need = new Need();
        need.setId(9L);
        need.setSpecimenId(8L);
        need.setNeedStatus(status);
        when(needs.findById(9L)).thenReturn(Optional.of(need));
        return need;
    }
}
