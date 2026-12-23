package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.dto.request.PatientRequest;
import com.labtrack.sampletracking.dto.response.PatientResponse;
import com.labtrack.sampletracking.model.Patient;
import com.labtrack.sampletracking.repository.PatientRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {
    @Mock private PatientRepository repository;
    @InjectMocks private PatientService service;

    @Test
    void createsPatientWithGeneratedNumberAndRequestFields() {
        when(repository.save(any(Patient.class))).then(returnsFirstArg());

        PatientResponse created = service.createPatient(request("Demo patient", "5550100"));

        assertThat(created.getPatientNo()).startsWith("PT");
        assertThat(created.getPatientName()).isEqualTo("Demo patient");
        assertThat(created.getPhone()).isEqualTo("5550100");
    }

    @Test
    void updatesPatientWithoutChangingTheBusinessNumber() {
        Patient existing = new Patient();
        existing.setId(5L);
        existing.setPatientNo("PT-5");
        when(repository.findById(5L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).then(returnsFirstArg());

        PatientResponse updated = service.updatePatient(5L, request("Updated patient", "5550101"));

        assertThat(updated.getId()).isEqualTo(5L);
        assertThat(updated.getPatientNo()).isEqualTo("PT-5");
        assertThat(updated.getPatientName()).isEqualTo("Updated patient");
        assertThat(updated.getPhone()).isEqualTo("5550101");
    }

    @Test
    void trimsNameFilterAndListsAllWhenItIsBlank() {
        Patient existing = new Patient();
        existing.setId(5L);
        existing.setPatientName("Demo patient");
        when(repository.findByPatientName("Demo patient")).thenReturn(List.of(existing));
        when(repository.findAll()).thenReturn(List.of(existing));

        assertThat(service.searchPatients(" Demo patient ")).extracting(PatientResponse::getId)
                .containsExactly(5L);
        assertThat(service.searchPatients(" ")).extracting(PatientResponse::getId).containsExactly(5L);
    }

    @Test
    void reportsMissingRecord() {
        assertThatThrownBy(() -> service.getPatientById(99L))
                .isInstanceOf(EntityNotFoundException.class).hasMessageContaining("99");
    }

    private PatientRequest request(String name, String value) {
        PatientRequest request = new PatientRequest();
        request.setPatientName(name);
        request.setPhone(value);
        return request;
    }
}
