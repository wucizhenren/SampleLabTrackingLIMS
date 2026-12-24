
package com.labtrack.sampletracking.controller;

import com.labtrack.sampletracking.dto.request.TestOrderRequest;
import com.labtrack.sampletracking.dto.response.TestOrderResponse;
import com.labtrack.sampletracking.service.TestOrderService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Controller class that handles test order-related API requests
 * and delegates business operations to TestOrderService.
 */
@RestController
@RequestMapping("/api/test-orders")
@Validated
@Tag(
        name = "Test Orders",
        description = "Operations for managing laboratory test orders."
)
public class TestOrderController {

    private final TestOrderService testOrderService;

    public TestOrderController(TestOrderService testOrderService) {
        this.testOrderService = testOrderService;
    }

    @Operation(summary = "List test orders")
    @GetMapping
    public ResponseEntity<List<TestOrderResponse>> listOrders() {
        return ResponseEntity.ok(testOrderService.listOrders());
    }

    /**
     * Create a new test order.
     *
     * @param request Test order creation information.
     * @return Created TestOrderResponse.
     */
    @Operation(
            summary = "Create a test order",
            description = "Creates a new laboratory test order."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Test order successfully created."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid test order information."
            )
    })
    @PostMapping("/create")
    public ResponseEntity<TestOrderResponse> createOrder(
            @Valid @RequestBody TestOrderRequest request) {

        TestOrderResponse created =
                testOrderService.createOrder(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(created);
    }

    /**
     * Get a test order by ID.
     *
     * @param id Test order ID.
     * @return Test order information.
     */
    @Operation(summary = "Get a test order by ID")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Test order found."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Test order not found."
            )
    })
    @GetMapping("/getorder/{id}")
    public ResponseEntity<TestOrderResponse> getOrder(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                testOrderService.getOrderById(id)
        );
    }

    /**
     * Search test orders by patient ID or doctor ID.
     *
     * @param patientId Patient ID.
     * @param doctorId Doctor ID.
     * @param request HTTP request carrying the search parameters.
     * @return List of matching test orders.
     */
    @Operation(
            summary = "Search test orders",
            description = "Searches test orders by patient ID or doctor ID. "
                    + "Exactly one search parameter should be provided."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Test orders successfully retrieved."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid search parameters."
            )
    })
    @GetMapping("/search")
    public ResponseEntity<List<TestOrderResponse>> searchOrders(
            @RequestParam(name = "patientId", required = false) Long patientId,
            @RequestParam(name = "doctorId", required = false) Long doctorId,
            HttpServletRequest request) {

        boolean hasPatientId = request.getParameterMap().containsKey("patientId");
        boolean hasDoctorId = request.getParameterMap().containsKey("doctorId");
        if (hasPatientId == hasDoctorId || (patientId == null && doctorId == null)) {
            return ResponseEntity.badRequest().build();
        }

        if (patientId != null) {
            return ResponseEntity.ok(
                    testOrderService.getOrdersByPatient(patientId)
            );
        }

        return ResponseEntity.ok(
                testOrderService.getOrdersByDoctor(doctorId)
        );
    }

    /**
     * Update the status of a test order.
     *
     * @param id Test order ID.
     * @param updatedStatus New order status.
     * @return Updated TestOrderResponse.
     */
    @Operation(summary = "Update test order status")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Test order status successfully updated."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid order status."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Test order not found."
            )
    })
    @PatchMapping("/updatestatus/{id}")
    public ResponseEntity<TestOrderResponse> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam @NotBlank String updatedStatus) {

        return ResponseEntity.ok(
                testOrderService.updateOrderStatus(id, updatedStatus)
        );
    }

    /**
     * Delete a test order by ID.
     *
     * @param id Test order ID.
     * @return HTTP 204 if deletion succeeds.
     */
    @Operation(summary = "Delete a test order")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Test order successfully deleted."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Test order not found."
            )
    })
    @DeleteMapping("/deleteorder/{id}")
    public ResponseEntity<Void> deleteOrder(
            @PathVariable @NotNull Long id) {

        testOrderService.deleteOrder(id);

        return ResponseEntity.noContent().build();
    }
}
