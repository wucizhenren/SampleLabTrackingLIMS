package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.dto.request.DoctorRequest;
import com.labtrack.sampletracking.dto.response.DoctorResponse;
import com.labtrack.sampletracking.model.Doctor;
import com.labtrack.sampletracking.repository.DoctorRepository;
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
class DoctorServiceTest {
    @Mock private DoctorRepository repository;
    @InjectMocks private DoctorService service;

    @Test
    void createsDoctorWithGeneratedNumberAndRequestFields() {
        when(repository.save(any(Doctor.class))).then(returnsFirstArg());

        DoctorResponse created = service.createDoctor(request("Demo doctor", "Laboratory"));

        assertThat(created.getDoctorNo()).startsWith("DR");
        assertThat(created.getDoctorName()).isEqualTo("Demo doctor");
        assertThat(created.getDepartment()).isEqualTo("Laboratory");
        assertThat(created.getEnabled()).isTrue();
    }

    @Test
    void updatesDoctorWithoutChangingTheBusinessNumber() {
        Doctor existing = new Doctor();
        existing.setId(5L);
        existing.setDoctorNo("DR-5");
        when(repository.findById(5L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).then(returnsFirstArg());

        DoctorResponse updated = service.updateDoctor(5L, request("Updated doctor", "Pathology"));

        assertThat(updated.getId()).isEqualTo(5L);
        assertThat(updated.getDoctorNo()).isEqualTo("DR-5");
        assertThat(updated.getDoctorName()).isEqualTo("Updated doctor");
        assertThat(updated.getDepartment()).isEqualTo("Pathology");
    }

    @Test
    void trimsNameFilterAndListsAllWhenItIsBlank() {
        Doctor existing = new Doctor();
        existing.setId(5L);
        existing.setDoctorName("Demo doctor");
        when(repository.findByDoctorName("Demo doctor")).thenReturn(List.of(existing));
        when(repository.findAll()).thenReturn(List.of(existing));

        assertThat(service.searchDoctors(" Demo doctor ")).extracting(DoctorResponse::getId)
                .containsExactly(5L);
        assertThat(service.searchDoctors(" ")).extracting(DoctorResponse::getId).containsExactly(5L);
    }

    @Test
    void reportsMissingRecord() {
        assertThatThrownBy(() -> service.getDoctorById(99L))
                .isInstanceOf(EntityNotFoundException.class).hasMessageContaining("99");
    }

    private DoctorRequest request(String name, String value) {
        DoctorRequest request = new DoctorRequest();
        request.setDoctorName(name);
        request.setDepartment(value);
        return request;
    }
}
