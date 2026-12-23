package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.Exceptions.TestOrderNotFoundException;
import com.labtrack.sampletracking.dto.request.TestOrderRequest;
import com.labtrack.sampletracking.dto.response.TestOrderResponse;
import com.labtrack.sampletracking.model.OrderItem;
import com.labtrack.sampletracking.model.TestItem;
import com.labtrack.sampletracking.model.TestOrder;
import com.labtrack.sampletracking.repository.OrderItemRepository;
import com.labtrack.sampletracking.repository.TestItemRepository;
import com.labtrack.sampletracking.repository.TestOrderRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TestOrderServiceTest {
    @Mock private TestOrderRepository orders;
    @Mock private OrderItemRepository orderItems;
    @Mock private TestItemRepository items;
    @InjectMocks private TestOrderService service;

    @Test
    void createsOrderWithAssociatedItemDetails() {
        TestOrder persisted = order();
        TestItem item = item(1);
        List<OrderItem> savedItems = new ArrayList<>();
        when(items.findById(11L)).thenReturn(Optional.of(item));
        when(orders.save(any(TestOrder.class))).thenAnswer(call -> {
            TestOrder created = call.getArgument(0);
            created.setId(persisted.getId());
            return created;
        });
        when(orders.findById(7L)).thenReturn(Optional.of(persisted));
        when(orderItems.findByOrderId(7L)).thenReturn(savedItems);
        when(orderItems.save(any(OrderItem.class))).thenAnswer(call -> {
            OrderItem created = call.getArgument(0);
            created.setId(17L);
            savedItems.add(created);
            return created;
        });

        TestOrderResponse result = service.createOrder(request(List.of(11L)));

        assertThat(result.getOrderNo()).startsWith("OR");
        assertThat(result.getStatus()).isEqualTo("PENDING");
        assertThat(result.getPatientId()).isEqualTo(3L);
        assertThat(result.getOrderItems()).singleElement().satisfies(detail -> {
            assertThat(detail.getId()).isEqualTo(17L);
            assertThat(detail.getTestItemId()).isEqualTo(11L);
            assertThat(detail.getItemCode()).isEqualTo("CBC");
        });
        assertThat(savedItems.get(0).getOrderId()).isEqualTo(7L);
    }

    @Test
    void rejectsDisabledItemBeforeSavingOrder() {
        when(items.findById(11L)).thenReturn(Optional.of(item(0)));

        assertThatThrownBy(() -> service.createOrder(request(List.of(11L))))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("disabled");
        verifyNoInteractions(orders, orderItems);
    }

    @Test
    void rejectsRepeatedItemIdsBeforeSavingOrder() {
        when(items.findById(11L)).thenReturn(Optional.of(item(1)));

        assertThatThrownBy(() -> service.createOrder(request(List.of(11L, 11L))))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Duplicate");
        verifyNoInteractions(orders, orderItems);
    }

    @Test
    void reportsMissingOrderAndMissingItemSeparately() {
        assertThatThrownBy(() -> service.getOrderById(99L)).isInstanceOf(TestOrderNotFoundException.class);
        assertThatThrownBy(() -> service.createOrder(request(List.of(11L))))
                .isInstanceOf(EntityNotFoundException.class).hasMessageContaining("Test item");
        verifyNoInteractions(orderItems);
    }

    @Test
    void listsOrdersByPatientOrDoctorAndUpdatesStatus() {
        TestOrder order = order();
        when(orders.findByPatientId(3L)).thenReturn(List.of(order));
        when(orders.findByDoctorId(4L)).thenReturn(List.of(order));
        when(orders.findById(7L)).thenReturn(Optional.of(order));
        when(orders.save(order)).then(returnsFirstArg());

        assertThat(service.getOrdersByPatient(3L)).extracting(TestOrderResponse::getId).containsExactly(7L);
        assertThat(service.getOrdersByDoctor(4L)).extracting(TestOrderResponse::getId).containsExactly(7L);
        assertThat(service.updateOrderStatus(7L, " COMPLETED ").getStatus()).isEqualTo("COMPLETED");
    }

    @Test
    void deletesItemsBeforeTheirOrder() {
        TestOrder order = order();
        OrderItem item = new OrderItem();
        List<OrderItem> details = List.of(item);
        when(orders.findById(7L)).thenReturn(Optional.of(order));
        when(orderItems.findByOrderId(7L)).thenReturn(details);

        service.deleteOrder(7L);

        InOrder writes = inOrder(orderItems, orders);
        writes.verify(orderItems).deleteAll(details);
        writes.verify(orders).delete(order);
    }

    private TestOrder order() {
        TestOrder order = new TestOrder();
        order.setId(7L);
        order.setPatientId(3L);
        order.setDoctorId(4L);
        return order;
    }

    private TestItem item(int enabled) {
        TestItem item = new TestItem();
        item.setId(11L);
        item.setItemCode("CBC");
        item.setEnabled(enabled);
        return item;
    }

    private TestOrderRequest request(List<Long> itemIds) {
        TestOrderRequest request = new TestOrderRequest();
        request.setPatientId(3L);
        request.setDoctorId(4L);
        request.setTestItemIds(itemIds);
        return request;
    }
}
