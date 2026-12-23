package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.dto.request.TestItemRequest;
import com.labtrack.sampletracking.dto.response.TestItemResponse;
import com.labtrack.sampletracking.model.TestItem;
import com.labtrack.sampletracking.repository.TestItemRepository;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TestItemServiceTest {
    @Mock private TestItemRepository items;
    @InjectMocks private TestItemService service;

    @Test
    void createsEnabledDictionaryEntry() {
        when(items.save(any(TestItem.class))).then(returnsFirstArg());

        TestItemResponse item = service.createTestItem(request());

        assertThat(item.getItemCode()).isEqualTo("CBC");
        assertThat(item.getItemName()).isEqualTo("Blood count");
        assertThat(item.getSpecimenType()).isEqualTo("BLOOD");
        assertThat(item.getEnabled()).isTrue();
    }

    @Test
    void rejectsDuplicateCodesAtCreationAndUpdate() {
        TestItem other = item(14L, 1);
        when(items.findByItemCode("CBC")).thenReturn(other);
        when(items.findById(11L)).thenReturn(Optional.of(item(11L, 1)));

        assertThatThrownBy(() -> service.createTestItem(request()))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("CBC");
        assertThatThrownBy(() -> service.updateTestItem(11L, request()))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("CBC");
        verify(items, never()).save(any(TestItem.class));
    }

    @Test
    void editsExistingEntryWithoutChangingAvailability() {
        TestItem item = item(11L, 0);
        when(items.findById(11L)).thenReturn(Optional.of(item));
        when(items.findByItemCode("CBC")).thenReturn(item);
        when(items.save(item)).then(returnsFirstArg());

        TestItemResponse updated = service.updateTestItem(11L, request());

        assertThat(updated.getItemName()).isEqualTo("Blood count");
        assertThat(updated.getEnabled()).isFalse();
        assertThat(service.updateEnabled(11L, true).getEnabled()).isTrue();
        assertThat(service.checkItemEnabled(11L)).isTrue();
    }

    @Test
    void searchesUsingTrimmedNameOrSpecimenType() {
        TestItem item = item(11L, 1);
        when(items.findByItemName("Blood count")).thenReturn(List.of(item));
        when(items.findBySpecimenType("BLOOD")).thenReturn(List.of(item));
        when(items.findAll()).thenReturn(List.of(item));

        assertThat(service.searchByName(" Blood count ")).extracting(TestItemResponse::getId).containsExactly(11L);
        assertThat(service.searchBySpecimenType(" BLOOD ")).extracting(TestItemResponse::getId).containsExactly(11L);
        assertThat(service.searchByName(" ")).extracting(TestItemResponse::getId).containsExactly(11L);
    }

    @Test
    void reportsMissingItem() {
        assertThatThrownBy(() -> service.getTestItemById(99L))
                .isInstanceOf(EntityNotFoundException.class).hasMessageContaining("99");
    }

    private TestItem item(long id, int enabled) {
        TestItem item = new TestItem();
        item.setId(id);
        item.setItemCode("CBC");
        item.setEnabled(enabled);
        return item;
    }

    private TestItemRequest request() {
        TestItemRequest request = new TestItemRequest();
        request.setItemCode("CBC");
        request.setItemName("Blood count");
        request.setSpecimenType("BLOOD");
        return request;
    }
}
