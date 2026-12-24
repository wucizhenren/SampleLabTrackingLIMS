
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
import com.labtrack.sampletracking.util.ConvertUtil;
import com.labtrack.sampletracking.util.NumberGenerator;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service layer for test order operations.
 */
@Service
@Transactional
public class TestOrderService {

    private final TestOrderRepository testOrderRepository;
    private final OrderItemRepository orderItemRepository;
    private final TestItemRepository testItemRepository;
    private final ConvertUtil convertUtil;

    public TestOrderService(
            TestOrderRepository testOrderRepository,
            OrderItemRepository orderItemRepository,
            TestItemRepository testItemRepository) {

        this.testOrderRepository = testOrderRepository;
        this.orderItemRepository = orderItemRepository;
        this.testItemRepository = testItemRepository;
        this.convertUtil = new ConvertUtil();
    }

    /**
     * 创建检验申请单
     */
    public TestOrderResponse createOrder(TestOrderRequest request) {

        validateOrder(request);

        TestOrder order = new TestOrder();

        order.setOrderNo(NumberGenerator.generateOrderNo());
        order.setPatientId(request.getPatientId());
        order.setEncounterId(request.getEncounterId());
        order.setDoctorId(request.getDoctorId());
        order.setRemark(request.getRemark());
        order.setStatus("PENDING");

        TestOrder savedOrder = testOrderRepository.save(order);

        addOrderItems(savedOrder.getId(), request.getTestItemIds());

        return getOrderResponse(savedOrder);
    }

    /**
     * 根据 ID 查询检验申请单
     */
    @Transactional(readOnly = true)
    public TestOrderResponse getOrderById(Long id) {

        TestOrder order = testOrderRepository.findById(id)
                .orElseThrow(() ->
                        new TestOrderNotFoundException(
                                "Test order not found with ID: " + id));

        return getOrderResponse(order);
    }

    @Transactional(readOnly = true)
    public List<TestOrderResponse> listOrders() {
        List<TestOrder> orders = testOrderRepository.findAll(Sort.by("id"));
        if (orders.isEmpty()) {
            return List.of();
        }

        List<Long> orderIds = orders.stream().map(TestOrder::getId).toList();
        List<OrderItem> orderItems = orderItemRepository.findByOrderIdInOrderByIdAsc(orderIds);
        Map<Long, List<OrderItem>> itemsByOrderId = orderItems.stream()
                .collect(Collectors.groupingBy(OrderItem::getOrderId));

        List<Long> itemIds = orderItems.stream().map(OrderItem::getTestItemId).distinct().toList();
        Map<Long, TestItem> testItemsById = testItemRepository.findAllById(itemIds).stream()
                .collect(Collectors.toMap(TestItem::getId, item -> item));

        return orders.stream()
                .map(order -> convertUtil.convertToOrderResponse(
                        order, itemsByOrderId.getOrDefault(order.getId(), List.of()), testItemsById))
                .toList();
    }

    /**
     * 查询患者的检验申请单
     */
    @Transactional(readOnly = true)
    public List<TestOrderResponse> getOrdersByPatient(Long patientId) {

        List<TestOrder> orders =
                testOrderRepository.findByPatientId(patientId);

        return convertOrdersToResponse(orders);
    }

    /**
     * 查询医生开立的检验申请单
     */
    @Transactional(readOnly = true)
    public List<TestOrderResponse> getOrdersByDoctor(Long doctorId) {

        List<TestOrder> orders =
                testOrderRepository.findByDoctorId(doctorId);

        return convertOrdersToResponse(orders);
    }

    /**
     * 更新检验申请单状态
     */
    public TestOrderResponse updateOrderStatus(
            Long id,
            String updatedStatus) {

        if (updatedStatus == null || updatedStatus.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Order status cannot be empty");
        }

        TestOrder order = testOrderRepository.findById(id)
                .orElseThrow(() ->
                        new TestOrderNotFoundException(
                                "Test order not found with ID: " + id));

        order.setStatus(updatedStatus.trim());

        TestOrder updatedOrder = testOrderRepository.save(order);

        return getOrderResponse(updatedOrder);
    }

    /**
     * 为检验申请单添加检验项目
     */
    public TestOrderResponse addOrderItems(
            Long orderId,
            List<Long> testItemIds) {

        TestOrder order = testOrderRepository.findById(orderId)
                .orElseThrow(() ->
                        new TestOrderNotFoundException(
                                "Test order not found with ID: " + orderId));

        if (testItemIds == null || testItemIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Test item IDs cannot be empty");
        }

        // 检查当前申请单中已经关联的项目
        List<OrderItem> existingItems =
                orderItemRepository.findByOrderId(orderId);

        Set<Long> existingTestItemIds = new HashSet<>();

        for (OrderItem item : existingItems) {
            existingTestItemIds.add(item.getTestItemId());
        }

        // 防止本次请求中出现重复项目
        Set<Long> requestItemIds = new HashSet<>();

        for (Long testItemId : testItemIds) {

            if (testItemId == null) {
                throw new IllegalArgumentException(
                        "Test item ID cannot be null");
            }

            if (!requestItemIds.add(testItemId)) {
                throw new IllegalArgumentException(
                        "Duplicate test item ID: " + testItemId);
            }

            if (existingTestItemIds.contains(testItemId)) {
                throw new IllegalArgumentException(
                        "Test item already exists in this order: "
                                + testItemId);
            }

            TestItem testItem = testItemRepository.findById(testItemId)
                    .orElseThrow(() ->
                            new EntityNotFoundException(
                                    "Test item not found with ID: "
                                            + testItemId));

            if (!Integer.valueOf(1).equals(testItem.getEnabled())) {
                throw new IllegalArgumentException(
                        "Test item is disabled: " + testItemId);
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(orderId);
            orderItem.setTestItemId(testItemId);
            orderItem.setStatus("PENDING");

            orderItemRepository.save(orderItem);
        }

        return getOrderResponse(order);
    }

    /**
     * 校验检验申请单及其检验项目
     */
    public void validateOrder(TestOrderRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Test order request cannot be null");
        }

        if (request.getPatientId() == null ||
                request.getPatientId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid patient ID");
        }

        if (request.getTestItemIds() == null ||
                request.getTestItemIds().isEmpty()) {
            throw new IllegalArgumentException(
                    "Test item IDs cannot be empty");
        }

        Set<Long> testItemIds = new HashSet<>();

        for (Long testItemId : request.getTestItemIds()) {

            if (testItemId == null || testItemId <= 0) {
                throw new IllegalArgumentException(
                        "Invalid test item ID");
            }

            if (!testItemIds.add(testItemId)) {
                throw new IllegalArgumentException(
                        "Duplicate test item ID: " + testItemId);
            }

            TestItem testItem = testItemRepository.findById(testItemId)
                    .orElseThrow(() ->
                            new EntityNotFoundException(
                                    "Test item not found with ID: "
                                            + testItemId));

            if (!Integer.valueOf(1).equals(testItem.getEnabled())) {
                throw new IllegalArgumentException(
                        "Test item is disabled: " + testItemId);
            }
        }
    }

    /**
     * 删除检验申请单
     */
    public void deleteOrder(Long id) {

        TestOrder order = testOrderRepository.findById(id)
                .orElseThrow(() ->
                        new TestOrderNotFoundException(
                                "Test order not found with ID: " + id));

        // 先删除申请项目，再删除申请单
        List<OrderItem> orderItems =
                orderItemRepository.findByOrderId(id);

        if (!orderItems.isEmpty()) {
            orderItemRepository.deleteAll(orderItems);
        }

        testOrderRepository.delete(order);
    }

    /**
     * 查询申请单及其关联项目，并转换为 Response DTO
     */
    private TestOrderResponse getOrderResponse(TestOrder order) {

        List<OrderItem> orderItems =
                orderItemRepository.findByOrderId(order.getId());

        Map<Long, TestItem> testItemsById = new HashMap<>();

        for (OrderItem orderItem : orderItems) {

            Long testItemId = orderItem.getTestItemId();

            if (!testItemsById.containsKey(testItemId)) {
                testItemRepository.findById(testItemId)
                        .ifPresent(testItem ->
                                testItemsById.put(testItemId, testItem));
            }
        }

        return convertUtil.convertToOrderResponse(
                order,
                orderItems,
                testItemsById
        );
    }

    /**
     * 将申请单列表转换为 Response DTO 列表
     */
    private List<TestOrderResponse> convertOrdersToResponse(
            List<TestOrder> orders) {

        List<TestOrderResponse> responses = new ArrayList<>();

        if (orders == null) {
            return responses;
        }

        for (TestOrder order : orders) {
            responses.add(getOrderResponse(order));
        }

        return responses;
    }
}
