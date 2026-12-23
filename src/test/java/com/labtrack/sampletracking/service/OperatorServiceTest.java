package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.dto.request.OperatorRequest;
import com.labtrack.sampletracking.dto.response.OperatorResponse;
import com.labtrack.sampletracking.model.OperatorUser;
import com.labtrack.sampletracking.repository.OperatorRepository;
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
class OperatorServiceTest {
    @Mock private OperatorRepository repository;
    @InjectMocks private OperatorService service;

    @Test
    void createsOperatorWithGeneratedNumberAndRequestFields() {
        when(repository.save(any(OperatorUser.class))).then(returnsFirstArg());

        OperatorResponse created = service.createOperator(request("Demo operator", "TRANSPORT"));

        assertThat(created.getOperatorNo()).startsWith("OP");
        assertThat(created.getOperatorName()).isEqualTo("Demo operator");
        assertThat(created.getRole()).isEqualTo("TRANSPORT");
        assertThat(created.getEnabled()).isTrue();
    }

    @Test
    void updatesOperatorWithoutChangingTheBusinessNumber() {
        OperatorUser existing = new OperatorUser();
        existing.setId(5L);
        existing.setOperatorNo("OP-5");
        when(repository.findById(5L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).then(returnsFirstArg());

        OperatorResponse updated = service.updateOperator(5L, request("Updated operator", "LAB"));

        assertThat(updated.getId()).isEqualTo(5L);
        assertThat(updated.getOperatorNo()).isEqualTo("OP-5");
        assertThat(updated.getOperatorName()).isEqualTo("Updated operator");
        assertThat(updated.getRole()).isEqualTo("LAB");
    }

    @Test
    void trimsNameFilterAndListsAllWhenItIsBlank() {
        OperatorUser existing = new OperatorUser();
        existing.setId(5L);
        existing.setOperatorName("Demo operator");
        when(repository.findByOperatorName("Demo operator")).thenReturn(List.of(existing));
        when(repository.findAll()).thenReturn(List.of(existing));

        assertThat(service.searchOperators(" Demo operator ")).extracting(OperatorResponse::getId)
                .containsExactly(5L);
        assertThat(service.searchOperators(" ")).extracting(OperatorResponse::getId).containsExactly(5L);
    }

    @Test
    void reportsMissingRecord() {
        assertThatThrownBy(() -> service.getOperatorById(99L))
                .isInstanceOf(EntityNotFoundException.class).hasMessageContaining("99");
    }

    private OperatorRequest request(String name, String value) {
        OperatorRequest request = new OperatorRequest();
        request.setOperatorName(name);
        request.setRole(value);
        return request;
    }
}
