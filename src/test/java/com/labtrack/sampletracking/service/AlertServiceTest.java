package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.Exceptions.AlertNotFoundException;
import com.labtrack.sampletracking.model.Alert;
import com.labtrack.sampletracking.model.Specimen;
import com.labtrack.sampletracking.model.SpecimenEvent;
import com.labtrack.sampletracking.repository.AlertRepository;
import com.labtrack.sampletracking.repository.SpecimenEventRepository;
import com.labtrack.sampletracking.repository.SpecimenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AlertServiceTest {
    private static final LocalDateTime FIXTURE_TIME = LocalDateTime.of(2025, 6, 1, 11, 0);

    @Mock private AlertRepository alerts;
    @Mock private SpecimenRepository specimens;
    @Mock private SpecimenEventRepository events;
    @InjectMocks private AlertService service;

    @BeforeEach
    void setThreshold() {
        ReflectionTestUtils.setField(service, "transportTimeoutMinutes", 30L);
    }

    @ParameterizedTest
    @CsvSource({"29, false", "30, true", "31, true"})
    void transportUsesTheStartEventAndIncludesTheThreshold(long minutesInTransit, boolean alertsExpected) {
        Specimen specimen = specimen();
        SpecimenEvent started = new SpecimenEvent();
        started.setEventTime(LocalDateTime.now().minusMinutes(minutesInTransit));
        when(specimens.findByCurrentStatus("IN_TRANSIT")).thenReturn(List.of(specimen));
        when(events.findFirstBySpecimenIdAndEventTypeAndToStatusOrderByEventTimeDescIdDesc(
                8L, "STATUS_CHANGED", "IN_TRANSIT")).thenReturn(Optional.of(started));
        if (alertsExpected) {
            when(alerts.save(any(Alert.class))).then(returnsFirstArg());
        }

        service.checkTransportTimeout();

        if (alertsExpected) {
            ArgumentCaptor<Alert> alert = ArgumentCaptor.forClass(Alert.class);
            verify(alerts).save(alert.capture());
            assertThat(alert.getValue().getAlertType()).isEqualTo("TRANSPORT_TIMEOUT");
            assertThat(alert.getValue().getThresholdValue()).isEqualByComparingTo("30");
            assertThat(alert.getValue().getActualValue()).isGreaterThanOrEqualTo(BigDecimal.valueOf(minutesInTransit));
        } else {
            verifyNoInteractions(alerts);
        }
    }

    @Test
    void legacyInTransitSpecimenFallsBackToCollectionTime() {
        Specimen legacy = specimen();
        legacy.setCollectedAt(LocalDateTime.now().minusHours(2));
        when(specimens.findByCurrentStatus("IN_TRANSIT")).thenReturn(List.of(legacy));
        when(alerts.save(any(Alert.class))).then(returnsFirstArg());

        service.checkTransportTimeout();

        ArgumentCaptor<Alert> alert = ArgumentCaptor.forClass(Alert.class);
        verify(alerts).save(alert.capture());
        assertThat(alert.getValue().getActualValue()).isGreaterThanOrEqualTo(BigDecimal.valueOf(120));
    }

    @Test
    void closedExpirationIncidentStaysDeduplicatedAcrossScans() {
        Specimen specimen = specimen();
        specimen.setExpireAt(FIXTURE_TIME.minusMinutes(5));
        Alert resolved = new Alert();
        resolved.setAlertStatus("RESOLVED");
        resolved.setAlertTime(FIXTURE_TIME.minusMinutes(4));
        when(specimens.findByExpireAtLessThanEqualAndCurrentStatusNotIn(
                any(LocalDateTime.class), eq(Set.of("DISPOSED", "CANCELLED")))).thenReturn(List.of(specimen));
        when(alerts.findBySpecimenIdAndAlertTypeOrderByAlertTimeDescIdDesc(8L, "SHELF_LIFE_EXPIRED"))
                .thenReturn(List.of(resolved));

        service.checkShelfLifeExpired();

        verify(alerts).findBySpecimenIdAndAlertTypeOrderByAlertTimeDescIdDesc(8L, "SHELF_LIFE_EXPIRED");
        verifyNoMoreInteractions(alerts);
    }

    @Test
    void expiryScanCreatesPendingAlertForNewExpiration() {
        Specimen specimen = specimen();
        specimen.setExpireAt(FIXTURE_TIME.minusMinutes(1));
        Alert olderAlert = new Alert();
        olderAlert.setAlertStatus("IGNORED");
        olderAlert.setAlertTime(FIXTURE_TIME.minusHours(1));
        when(specimens.findByExpireAtLessThanEqualAndCurrentStatusNotIn(
                any(LocalDateTime.class), eq(Set.of("DISPOSED", "CANCELLED")))).thenReturn(List.of(specimen));
        when(alerts.findBySpecimenIdAndAlertTypeOrderByAlertTimeDescIdDesc(8L, "SHELF_LIFE_EXPIRED"))
                .thenReturn(List.of(olderAlert));
        when(alerts.save(any(Alert.class))).then(returnsFirstArg());

        service.checkShelfLifeExpired();

        ArgumentCaptor<Alert> alert = ArgumentCaptor.forClass(Alert.class);
        verify(alerts).save(alert.capture());
        assertThat(alert.getValue().getSpecimenId()).isEqualTo(8L);
        assertThat(alert.getValue().getAlertType()).isEqualTo("SHELF_LIFE_EXPIRED");
        assertThat(alert.getValue().getAlertStatus()).isEqualTo("PENDING");
    }

    @Test
    void canResolveAnAlertAndQueryItBySpecimen() {
        Alert alert = new Alert();
        alert.setId(18L);
        alert.setSpecimenId(8L);
        alert.setAlertStatus("PENDING");
        when(alerts.findById(18L)).thenReturn(Optional.of(alert));
        when(alerts.findBySpecimenId(8L)).thenReturn(List.of(alert));
        when(alerts.save(alert)).thenReturn(alert);

        assertThat(service.updateAlertStatus(18L, "RESOLVED").getAlertStatus()).isEqualTo("RESOLVED");
        assertThat(service.getAlertsBySpecimen(8L)).singleElement()
                .satisfies(result -> assertThat(result.getId()).isEqualTo(18L));
    }

    @Test
    void rejectsUnknownStatusAndReportsMissingAlert() {
        assertThatThrownBy(() -> service.updateAlertStatus(18L, "UNKNOWN"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.getAlertById(99L))
                .isInstanceOf(AlertNotFoundException.class).hasMessageContaining("99");
    }

    private Specimen specimen() {
        Specimen specimen = new Specimen();
        specimen.setId(8L);
        specimen.setSpecimenNo("SP-8");
        specimen.setCollectedAt(FIXTURE_TIME.minusHours(2));
        return specimen;
    }
}
