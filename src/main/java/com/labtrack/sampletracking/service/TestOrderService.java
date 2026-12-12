
package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.model.TestOrder;
import com.labtrack.sampletracking.model.OrderItem;
import com.labtrack.sampletracking.model.TestItem;

import com.labtrack.sampletracking.repository.TestOrderRepository;
import com.labtrack.sampletracking.repository.OrderItemRepository;
import com.labtrack.sampletracking.repository.TestItemRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class TestOrderService {

    private final TestOrderRepository testOrderRepository;
    private final OrderItemRepository orderItemRepository;
    private final TestItemRepository testItemRepository;

    public TestOrderService(
            TestOrderRepository testOrderRepository,
            OrderItemRepository orderItemRepository,
            TestItemRepository testItemRepository) {

        this.testOrderRepository = testOrderRepository;
        this.orderItemRepository = orderItemRepository;
        this.testItemRepository = testItemRepository;
    }

    /**
     * 创建检验申请单
     */
    public TestOrder createOrder(TestOrder testOrder) {

        if (testOrder == null) {
            throw new IllegalArgumentException(
                    "Test order cannot be null");
        }

        validateOrder(testOrder);

        if (testOrder.getOrderNo() == null ||
                testOrder.getOrderNo().isBlank()) {
            throw new IllegalArgumentException(
                    "Order number cannot be empty");
        }

        if (testOrderRepository.findByOrderNo(
                testOrder.getOrderNo()).isPresent()) {
            throw new IllegalArgumentException(
                    "Order number already exists: "
                            + testOrder.getOrderNo());
        }

        if (testOrder.getCreatedAt() == null) {
            testOrder.setCreatedAt(LocalDateTime.now());
        }

        if (testOrder.getStatus() == null ||
                testOrder.getStatus().isBlank()) {
            testOrder.setStatus("PENDING");
        }

        return testOrderRepository.save(testOrder);
    }

    /**
     * 根据 ID 查询申请单
     */
    @Transactional(readOnly = true)
    public TestOrder getOrderById(Long orderId) {

        return testOrderRepository.findById(orderId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Test order not found: " + orderId));
    }

    /**
     * 查询患者的所有检验申请
     */
    @Transactional(readOnly = true)
    public List<TestOrder> getOrdersByPatient(Long patientId) {

        if (patientId == null) {
            throw new IllegalArgumentException(
                    "Patient ID cannot be null");
        }

        return testOrderRepository.findByPatientId(patientId);
    }

    /**
     * 查询医生开立的所有检验申请
     */
    @Transactional(readOnly = true)
    public List<TestOrder> getOrdersByDoctor(Long doctorId) {

        if (doctorId == null) {
            throw new IllegalArgumentException(
                    "Doctor ID cannot be null");
        }

        return testOrderRepository.findByDoctorId(doctorId);
    }

    /**
     * 更新申请单状态
     */
    public TestOrder updateOrderStatus(
            Long orderId,
            String newStatus) {

        if (newStatus == null || newStatus.isBlank()) {
            throw new IllegalArgumentException(
                    "Order status cannot be empty");
        }

        TestOrder testOrder = getOrderById(orderId);

        testOrder.setStatus(newStatus.trim());

        return testOrderRepository.save(testOrder);
    }

    /**
     * 为申请单添加检验项目
     *
     * 一个申请单可以包含多个检验项目。
     */
    public List<OrderItem> addOrderItems(
            Long orderId,
            List<Long> testItemIds) {

        if (testItemIds == null || testItemIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Test item list cannot be empty");
        }

        TestOrder testOrder = getOrderById(orderId);

        List<OrderItem> orderItems = new ArrayList<>();

        for (Long testItemId : testItemIds) {

            if (testItemId == null) {
                throw new IllegalArgumentException(
                        "Test item ID cannot be null");
            }

            TestItem testItem = testItemRepository.findById(
                    testItemId)
                    .orElseThrow(() ->
                            new EntityNotFoundException(
                                    "Test item not found: "
                                            + testItemId));

            if (!Boolean.TRUE.equals(testItem.getEnabled())) {
                throw new IllegalArgumentException(
                        "Test item is disabled: "
                                + testItem.getItemName());
            }

            OrderItem orderItem = new OrderItem();

            orderItem.setOrder(testOrder);
            orderItem.setTestItem(testItem);
            orderItem.setStatus("PENDING");
            orderItem.setCreatedAt(LocalDateTime.now());

            orderItems.add(orderItem);
        }

        return orderItemRepository.saveAll(orderItems);
    }

    /**
     * 校验检验申请单
     */
    public void validateOrder(TestOrder testOrder) {

        if (testOrder == null) {
            throw new IllegalArgumentException(
                    "Test order cannot be null");
        }

        if (testOrder.getPatientId() == null) {
            throw new IllegalArgumentException(
                    "Patient ID cannot be null");
        }

        if (testOrder.getDoctorId() == null) {
            throw new IllegalArgumentException(
                    "Doctor ID cannot be null");
        }

        if (testOrder.getStatus() != null &&
                !testOrder.getStatus().isBlank()) {

            List<String> validStatuses = List.of(
                    "PENDING",
                    "IN_PROGRESS",
                    "COMPLETED",
                    "CANCELLED"
            );

            if (!validStatuses.contains(testOrder.getStatus())) {
                throw new IllegalArgumentException(
                        "Invalid order status: "
                                + testOrder.getStatus());
            }
        }
    }
}
