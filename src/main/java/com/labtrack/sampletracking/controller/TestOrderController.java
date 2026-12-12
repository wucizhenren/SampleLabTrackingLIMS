package com.labtrack.sampletracking.controller;

import com.labtrack.sampletracking.dto.request.TestOrderRequest;
import com.labtrack.sampletracking.dto.response.TestOrderResponse;
import com.labtrack.sampletracking.service.TestOrderService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Test Orders", description = "Operations for managing test orders.")
public class TestOrderController {

    private final TestOrderService testOrderService;

    public TestOrderController(TestOrderService testOrderService) {
        this.testOrderService = testOrderService;
    }

    /**
     * Create a new test order.
     */
    @Operation(summary = "Create a new test order")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Test order created successfully.")
    })
    @PostMapping("/create")
    public ResponseEntity<TestOrderResponse> createOrder(
            @Valid @RequestBody TestOrderRequest request) {

        TestOrderResponse created = testOrderService.createOrder(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Get a test order by ID.
     */
    @Operation(summary = "Get a test order by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Test order found."),
        @ApiResponse(responseCode = "404", description = "Test order not found.")
    })
    @GetMapping("/getorder/{id}")
    public ResponseEntity<TestOrderResponse> getOrder(
            @PathVariable Long id) {

        return ResponseEntity.ok(testOrderService.getOrderById(id));
    }

    /**
     * List test orders by patient ID or doctor ID.
     */
    @Operation(summary = "List test orders by patient or doctor")
    @GetMapping("/listorders")
    public ResponseEntity<List<TestOrderResponse>> listOrders(
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) Long doctorId) {

        if (patientId != null && doctorId == null) {
            return ResponseEntity.ok(
                    testOrderService.getOrdersByPatient(patientId));
        }

        if (doctorId != null && patientId == null) {
            return ResponseEntity.ok(
                    testOrderService.getOrdersByDoctor(doctorId));
        }

        throw new IllegalArgumentException(
                "Please provide either patientId or doctorId.");
    }

    /**
     * Search test orders by patient ID or doctor ID.
     */
    @Operation(summary = "Search test orders by patient or doctor")
    @GetMapping("/search")
    public ResponseEntity<List<TestOrderResponse>> searchOrders(
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) Long doctorId) {

        if (patientId != null && doctorId == null) {
            return ResponseEntity.ok(
                    testOrderService.getOrdersByPatient(patientId));
        }

        if (doctorId != null && patientId == null) {
            return ResponseEntity.ok(
                    testOrderService.getOrdersByDoctor(doctorId));
        }

        throw new IllegalArgumentException(
                "Please provide either patientId or doctorId.");
    }

    /**
     * Update the status of a test order.
     */
    @Operation(summary = "Update test order status")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Test order status updated."),
        @ApiResponse(responseCode = "404", description = "Test order not found.")
    })
    @PatchMapping("/updatestatus/{id}")
    public ResponseEntity<TestOrderResponse> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam String updatedStatus) {

        return ResponseEntity.ok(
                testOrderService.updateOrderStatus(id, updatedStatus));
    }

    /**
     * Delete a test order.
     */
    @Operation(summary = "Delete a test order")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Test order deleted."),
        @ApiResponse(responseCode = "404", description = "Test order not found.")
    })
    @DeleteMapping("/deleteorder/{id}")
    public ResponseEntity<Void> deleteOrder(
            @PathVariable Long id) {

        testOrderService.deleteOrder(id);

        return ResponseEntity.noContent().build();
    }
}