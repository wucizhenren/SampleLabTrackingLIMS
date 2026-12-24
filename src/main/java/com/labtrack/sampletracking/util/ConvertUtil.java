package com.labtrack.sampletracking.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.labtrack.sampletracking.dto.response.AlertResponse;
import com.labtrack.sampletracking.dto.response.NeedResponse;
import com.labtrack.sampletracking.dto.response.SpecimenEventResponse;
import com.labtrack.sampletracking.dto.response.SpecimenResponse;
import com.labtrack.sampletracking.dto.response.TestOrderResponse;
import com.labtrack.sampletracking.model.Alert;
import com.labtrack.sampletracking.model.Need;
import com.labtrack.sampletracking.model.OrderItem;
import com.labtrack.sampletracking.model.Specimen;
import com.labtrack.sampletracking.model.SpecimenEvent;
import com.labtrack.sampletracking.model.TestItem;
import com.labtrack.sampletracking.model.TestOrder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility class for converting Model objects to Response DTOs.
 *
 * This class separates database entities from API response objects,
 * preventing Controllers from directly exposing database models.
 */
public class ConvertUtil {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Convert one Specimen object to SpecimenResponse.
     */
    public SpecimenResponse convertToSpecimenResponse(Specimen specimen) {
        if (specimen == null) {
            return null;
        }

        SpecimenResponse response = new SpecimenResponse();

        response.setId(specimen.getId());
        response.setSpecimenNo(specimen.getSpecimenNo());
        response.setPatientId(specimen.getPatientId());
        response.setSpecimenType(specimen.getSpecimenType());
        response.setContainerType(specimen.getContainerType());
        response.setCollectedAt(specimen.getCollectedAt());
        response.setCollectorId(specimen.getCollectorId());
        response.setCurrentStatus(specimen.getCurrentStatus());
        response.setQualityStatus(specimen.getQualityStatus());
        response.setCurrentLocation(specimen.getCurrentLocation());
        response.setCurrentNodeId(specimen.getCurrentNodeId());
        response.setStorageTemperature(specimen.getStorageTemperature());
        response.setExpireAt(specimen.getExpireAt());
        response.setCreatedAt(specimen.getCreatedAt());
        response.setUpdatedAt(specimen.getUpdatedAt());
        response.setRemark(specimen.getRemark());

        return response;
    }

    /**
     * Convert a list of Specimen objects to SpecimenResponse objects.
     */
    public List<SpecimenResponse> convertToSpecimenResponse(
            List<Specimen> specimens) {

        List<SpecimenResponse> responses = new ArrayList<>();

        if (specimens == null) {
            return responses;
        }

        for (Specimen specimen : specimens) {
            responses.add(convertToSpecimenResponse(specimen));
        }

        return responses;
    }

    /**
     * Convert one SpecimenEvent object to SpecimenEventResponse.
     */
    public SpecimenEventResponse convertToEventResponse(
            SpecimenEvent event) {

        if (event == null) {
            return null;
        }

        SpecimenEventResponse response = new SpecimenEventResponse();

        response.setId(event.getId());
        response.setEventNo(event.getEventNo());
        response.setSpecimenId(event.getSpecimenId());
        response.setEventType(event.getEventType());
        response.setFromStatus(event.getFromStatus());
        response.setToStatus(event.getToStatus());
        response.setOperatorId(event.getOperatorId());
        response.setEventTime(event.getEventTime());
        response.setLocation(event.getLocation());
        response.setFromNodeId(event.getFromNodeId());
        response.setToNodeId(event.getToNodeId());
        response.setDescription(event.getDescription());
        response.setCreatedAt(event.getCreatedAt());

        // Convert JSON string stored in the database to a Map.
        response.setExtraData(convertExtraData(event.getExtraData()));

        return response;
    }

    /**
     * Convert a list of SpecimenEvent objects to response objects.
     */
    public List<SpecimenEventResponse> convertToEventResponse(
            List<SpecimenEvent> events) {

        List<SpecimenEventResponse> responses = new ArrayList<>();

        if (events == null) {
            return responses;
        }

        for (SpecimenEvent event : events) {
            responses.add(convertToEventResponse(event));
        }

        return responses;
    }

    /**
     * Convert JSON extra_data to Map.
     */
    private Map<String, Object> convertExtraData(String extraData) {

        if (extraData == null || extraData.trim().isEmpty()) {
            return null;
        }

        try {
            return objectMapper.readValue(
                    extraData,
                    new TypeReference<Map<String, Object>>() {}
            );
        } catch (Exception e) {
            // Return null if the stored JSON data is invalid.
            return null;
        }
    }

    /**
     * Convert one Alert object to AlertResponse.
     */
    public AlertResponse convertToAlertResponse(Alert alert) {

        if (alert == null) {
            return null;
        }

        AlertResponse response = new AlertResponse();

        response.setId(alert.getId());
        response.setAlertNo(alert.getAlertNo());
        response.setSpecimenId(alert.getSpecimenId());
        response.setAlertType(alert.getAlertType());
        response.setAlertTime(alert.getAlertTime());
        response.setAlertStatus(alert.getAlertStatus());
        response.setThresholdValue(alert.getThresholdValue());
        response.setActualValue(alert.getActualValue());
        response.setDescription(alert.getDescription());
        response.setCreatedAt(alert.getCreatedAt());
        response.setUpdatedAt(alert.getUpdatedAt());

        return response;
    }

    /**
     * Convert a list of Alert objects to AlertResponse objects.
     */
    public List<AlertResponse> convertToAlertResponse(
            List<Alert> alerts) {

        List<AlertResponse> responses = new ArrayList<>();

        if (alerts == null) {
            return responses;
        }

        for (Alert alert : alerts) {
            responses.add(convertToAlertResponse(alert));
        }

        return responses;
    }

    /**
     * Convert one Need object to NeedResponse.
     */
    public NeedResponse convertToNeedResponse(Need need) {

        if (need == null) {
            return null;
        }

        NeedResponse response = new NeedResponse();

        response.setId(need.getId());
        response.setNeedNo(need.getNeedNo());
        response.setSpecimenId(need.getSpecimenId());
        response.setSourceEventId(need.getSourceEventId());
        response.setSourceAlertId(need.getSourceAlertId());
        response.setNeedType(need.getNeedType());
        response.setReasonType(need.getReasonType());
        response.setNeedStatus(need.getNeedStatus());
        response.setDescription(need.getDescription());
        response.setTargetDepartment(need.getTargetDepartment());
        response.setTargetUserId(need.getTargetUserId());
        response.setCreatedAt(need.getCreatedAt());
        response.setSentAt(need.getSentAt());
        response.setHandledAt(need.getHandledAt());
        response.setHandlerId(need.getHandlerId());
        response.setHandleResult(need.getHandleResult());
        response.setUpdatedAt(need.getUpdatedAt());

        return response;
    }

    /**
     * Convert a list of Need objects to NeedResponse objects.
     */
    public List<NeedResponse> convertToNeedResponse(
            List<Need> needs) {

        List<NeedResponse> responses = new ArrayList<>();

        if (needs == null) {
            return responses;
        }

        for (Need need : needs) {
            responses.add(convertToNeedResponse(need));
        }

        return responses;
    }

    /**
     * Convert one TestOrder object and its associated OrderItems
     * to TestOrderResponse.
     *
     * @param order the test order
     * @param orderItems associated order items
     * @param testItemsById test items indexed by their IDs
     */
    public TestOrderResponse convertToOrderResponse(
            TestOrder order,
            List<OrderItem> orderItems,
            Map<Long, TestItem> testItemsById) {

        if (order == null) {
            return null;
        }

        TestOrderResponse response = new TestOrderResponse();

        response.setId(order.getId());
        response.setOrderNo(order.getOrderNo());
        response.setPatientId(order.getPatientId());
        response.setEncounterId(order.getEncounterId());
        response.setDoctorId(order.getDoctorId());
        response.setCreatedAt(order.getCreatedAt());
        response.setStatus(order.getStatus());
        response.setRemark(order.getRemark());

        List<TestOrderResponse.OrderItemInfo> itemResponses =
                new ArrayList<>();

        if (orderItems != null) {
            for (OrderItem orderItem : orderItems) {

                if (orderItem == null) {
                    continue;
                }

                TestOrderResponse.OrderItemInfo itemResponse =
                        new TestOrderResponse.OrderItemInfo();

                itemResponse.setId(orderItem.getId());
                itemResponse.setTestItemId(orderItem.getTestItemId());
                itemResponse.setStatus(orderItem.getStatus());
                itemResponse.setCreatedAt(orderItem.getCreatedAt());

                // Obtain test item information using testItemId.
                if (testItemsById != null) {
                    TestItem testItem =
                            testItemsById.get(orderItem.getTestItemId());

                    if (testItem != null) {
                        itemResponse.setItemCode(testItem.getItemCode());
                        itemResponse.setItemName(testItem.getItemName());
                    }
                }

                itemResponses.add(itemResponse);
            }
        }

        response.setOrderItems(itemResponses);

        return response;
    }

    /**
     * Convert a TestOrder and its associated data to TestOrderResponse.
     * This overload accepts a List of TestItem objects.
     */
    public TestOrderResponse convertToOrderResponse(
            TestOrder order,
            List<OrderItem> orderItems,
            List<TestItem> testItems) {

        Map<Long, TestItem> testItemsById = new HashMap<>();

        if (testItems != null) {
            for (TestItem testItem : testItems) {
                if (testItem != null) {
                    testItemsById.put(testItem.getId(), testItem);
                }
            }
        }

        return convertToOrderResponse(
                order,
                orderItems,
                testItemsById
        );
    }
}
