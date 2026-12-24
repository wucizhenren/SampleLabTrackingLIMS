
package com.labtrack.sampletracking.controller;

import com.labtrack.sampletracking.dto.response.AlertResponse;
import com.labtrack.sampletracking.service.AlertService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Controller for specimen alert operations.
 *
 * Provides APIs for querying alerts and updating alert status.
 */
@RestController
@RequestMapping("/api/alerts")
@Tag(name = "Alerts", description = "Operations for managing specimen alerts.")
public class AlertController {

    private final AlertService alertService;

    /**
     * Constructor injection.
     */
    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @Operation(
            summary = "List alerts",
            description = "Filters are optional and combined. ACTIVE also matches PENDING and PROCESSING."
    )
    @GetMapping
    public ResponseEntity<List<AlertResponse>> listAlerts(
            @RequestParam(name = "specimenId", required = false) Long specimenId,
            @RequestParam(name = "alertStatus", required = false) String alertStatus,
            @RequestParam(name = "alertType", required = false) String alertType) {

        return ResponseEntity.ok(alertService.listAlerts(specimenId, alertStatus, alertType));
    }

    /**
     * Get an alert by ID.
     *
     * @param id alert ID
     * @return AlertResponse
     */
    @Operation(summary = "Get an alert by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Alert found."),
            @ApiResponse(responseCode = "404", description = "Alert not found.")
    })
    @GetMapping("/{id}")
    public ResponseEntity<AlertResponse> getAlert(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                alertService.getAlertById(id));
    }

    /**
     * Update the processing status of an alert.
     *
     * @param id alert ID
     * @param newStatus new alert status
     * @return updated AlertResponse
     */
    @Operation(summary = "Update alert processing status")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Alert status updated successfully."),
            @ApiResponse(responseCode = "400",
                    description = "Invalid alert status."),
            @ApiResponse(responseCode = "404",
                    description = "Alert not found.")
    })
    @PatchMapping("/{id}/status")
    public ResponseEntity<AlertResponse> updateAlertStatus(
            @PathVariable Long id,
            @RequestParam String newStatus) {

        return ResponseEntity.ok(
                alertService.updateAlertStatus(id, newStatus));
    }

    /**
     * Get all alerts associated with a specimen.
     *
     * @param specimenId specimen ID
     * @return list of AlertResponse
     */
    @Operation(summary = "Get alerts associated with a specimen")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Specimen alerts retrieved successfully.")
    })
    @GetMapping("/specimen/{specimenId}")
    public ResponseEntity<List<AlertResponse>> getSpecimenAlerts(
            @PathVariable Long specimenId) {

        return ResponseEntity.ok(
                alertService.getAlertsBySpecimen(specimenId));
    }
}
