package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.Exceptions.InvalidStateTransitionException;
import com.labtrack.sampletracking.Exceptions.SpecimenNotFoundException;
import com.labtrack.sampletracking.dto.request.SpecimenRequest;
import com.labtrack.sampletracking.dto.request.SpecimenStatusRequest;
import com.labtrack.sampletracking.dto.request.SpecimenUpdateRequest;
import com.labtrack.sampletracking.dto.response.SpecimenResponse;
import com.labtrack.sampletracking.model.OrderItem;
import com.labtrack.sampletracking.model.Specimen;
import com.labtrack.sampletracking.model.SpecimenOrderItem;
import com.labtrack.sampletracking.repository.OrderItemRepository;
import com.labtrack.sampletracking.repository.SpecimenOrderItemRepository;
import com.labtrack.sampletracking.repository.SpecimenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SpecimenServiceTest {
    @Mock private SpecimenRepository specimens;
    @Mock private SpecimenOrderItemRepository links;
    @Mock private OrderItemRepository orderItems;
    @Mock private SpecimenEventService events;
    @Mock private SceneNodeService sceneNodes;

    private SpecimenService service;

    @BeforeEach
    void setUp() {
        service = new SpecimenService(specimens, links, orderItems, new SpecimenStateMachine(), events, sceneNodes);
    }

    @Test
    void createsWaitingSpecimenAndLinksEachRequestedOrderItemOnce() {
        SpecimenRequest request = new SpecimenRequest();
        request.setPatientId(10L);
        request.setSpecimenType("BLOOD");
        request.setOrderItemIds(List.of(30L, 30L));

        Specimen persisted = specimen(5L, 10L, "WAITING_TRANSPORT", "BLOOD");
        when(specimens.save(any(Specimen.class))).thenAnswer(call -> {
            Specimen captured = call.getArgument(0);
            captured.setId(persisted.getId());
            return captured;
        });
        when(specimens.findById(5L)).thenReturn(Optional.of(persisted));
        when(links.findBySpecimenId(5L)).thenReturn(new ArrayList<>());
        OrderItem item = new OrderItem();
        item.setId(30L);
        when(orderItems.findById(30L)).thenReturn(Optional.of(item));
        when(links.save(any(SpecimenOrderItem.class))).then(returnsFirstArg());

        SpecimenResponse result = service.createSpecimen(request);

        assertThat(result.getId()).isEqualTo(5L);
        assertThat(result.getSpecimenNo()).startsWith("SP");
        assertThat(result.getCurrentStatus()).isEqualTo("WAITING_TRANSPORT");
        assertThat(result.getQualityStatus()).isEqualTo("PENDING");
        assertThat(result.getCollectedAt()).isNotNull();
        ArgumentCaptor<SpecimenOrderItem> link = ArgumentCaptor.forClass(SpecimenOrderItem.class);
        verify(links).save(link.capture());
        assertThat(link.getValue().getSpecimenId()).isEqualTo(5L);
        assertThat(link.getValue().getOrderItemId()).isEqualTo(30L);
    }

    @Test
    void changingStatusPersistsLocationAndRecordsTransition() {
        Specimen specimen = specimen(5L, 10L, "WAITING_TRANSPORT", "BLOOD");
        when(specimens.findByIdForUpdate(5L)).thenReturn(Optional.of(specimen));
        when(specimens.save(any(Specimen.class))).then(returnsFirstArg());

        SpecimenResponse result = service.updateSpecimenStatus(5L, transitionTo("IN_TRANSIT"));

        assertThat(result.getCurrentStatus()).isEqualTo("IN_TRANSIT");
        assertThat(result.getCurrentLocation()).isEqualTo("Dispatch");
        verify(events).recordEvent(eq(5L), eq(SpecimenEventService.STATUS_CHANGED), eq("WAITING_TRANSPORT"),
                eq("IN_TRANSIT"), eq(12L), any(LocalDateTime.class), eq("Dispatch"), isNull(), isNull(), isNull(), isNull());
    }

    @Test
    void illegalTransitionLeavesStatusAndEventsUnchanged() {
        Specimen specimen = specimen(5L, 10L, "WAITING_TRANSPORT", "BLOOD");
        when(specimens.findByIdForUpdate(5L)).thenReturn(Optional.of(specimen));

        assertThatThrownBy(() -> service.updateSpecimenStatus(5L, transitionTo("STORED")))
                .isInstanceOf(InvalidStateTransitionException.class);
        assertThat(specimen.getCurrentStatus()).isEqualTo("WAITING_TRANSPORT");
        verify(specimens, never()).save(any(Specimen.class));
        verifyNoInteractions(events);
    }

    @Test
    void missingSpecimenHasDomainExceptionForIdAndNumber() {
        assertThatThrownBy(() -> service.getSpecimenById(39L))
                .isInstanceOf(SpecimenNotFoundException.class).hasMessageContaining("39");
        assertThatThrownBy(() -> service.getSpecimenByNo("SP-MISSING"))
                .isInstanceOf(SpecimenNotFoundException.class).hasMessageContaining("SP-MISSING");
    }

    @Test
    void combinedSearchFiltersByPatientStatusAndType() {
        when(specimens.findAll()).thenReturn(List.of(
                specimen(5L, 10L, "IN_TRANSIT", "BLOOD"),
                specimen(6L, 11L, "IN_TRANSIT", "BLOOD"),
                specimen(7L, 10L, "RECEIVED", "BLOOD"),
                specimen(8L, 10L, "IN_TRANSIT", "URINE")));

        assertThat(service.searchSpecimens(10L, "IN_TRANSIT", "BLOOD"))
                .extracting(SpecimenResponse::getId).containsExactly(5L);
        assertThat(service.getAllSpecimens()).hasSize(4);
    }

    @Test
    void updatingBasicAndQualityInformationPreservesLifecycleStatus() {
        Specimen specimen = specimen(5L, 10L, "RECEIVED", "BLOOD");
        when(specimens.findByIdForUpdate(5L)).thenReturn(Optional.of(specimen));
        when(specimens.save(any(Specimen.class))).then(returnsFirstArg());
        SpecimenUpdateRequest request = new SpecimenUpdateRequest();
        request.setSpecimenType("BLOOD");
        request.setCurrentLocation("Lab bench");
        request.setRemark("Relabeled");

        SpecimenResponse updated = service.updateSpecimenInfo(5L, request);
        assertThat(updated.getCurrentLocation()).isEqualTo("Lab bench");
        assertThat(updated.getRemark()).isEqualTo("Relabeled");

        SpecimenResponse qualityUpdated = service.updateQualityStatus(5L, "QUALIFIED");
        assertThat(qualityUpdated.getQualityStatus()).isEqualTo("QUALIFIED");
        assertThat(qualityUpdated.getCurrentStatus()).isEqualTo("RECEIVED");
        assertThatThrownBy(() -> service.updateQualityStatus(5L, " "))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(events);
    }

    private Specimen specimen(long id, long patientId, String status, String type) {
        Specimen specimen = new Specimen();
        specimen.setId(id);
        specimen.setPatientId(patientId);
        specimen.setCurrentStatus(status);
        specimen.setSpecimenType(type);
        return specimen;
    }

    private SpecimenStatusRequest transitionTo(String status) {
        SpecimenStatusRequest request = new SpecimenStatusRequest();
        request.setTargetStatus(status);
        request.setOperatorId(12L);
        request.setLocation("Dispatch");
        return request;
    }
}
