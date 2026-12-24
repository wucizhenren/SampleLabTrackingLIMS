
package com.labtrack.sampletracking.controller;

import com.labtrack.sampletracking.dto.request.NeedRequest;
import com.labtrack.sampletracking.dto.response.NeedResponse;
import com.labtrack.sampletracking.service.NeedService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Controller for managing specimen processing needs.
 */
@RestController
@RequestMapping("/api/needs")
@Tag(
        name = "Needs",
        description = "Operations for managing specimen processing needs."
)
public class NeedController {

    private final NeedService needService;

    public NeedController(NeedService needService) {
        this.needService = needService;
    }

    /**
     * Create a new processing need.
     */
    @Operation(summary = "Create a new processing need")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Processing need created successfully."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request parameters."
            )
    })
    @PostMapping
    public ResponseEntity<NeedResponse> createNeed(
            @Valid @RequestBody NeedRequest request) {

        NeedResponse created = needService.createNeed(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(
            summary = "List processing needs",
            description = "Filters are optional and combined. PENDING also matches PENDING_SEND."
    )
    @GetMapping
    public ResponseEntity<List<NeedResponse>> listNeeds(
            @RequestParam(name = "specimenId", required = false) Long specimenId,
            @RequestParam(name = "needStatus", required = false) String needStatus,
            @RequestParam(name = "reasonType", required = false) String reasonType) {

        return ResponseEntity.ok(needService.listNeeds(specimenId, needStatus, reasonType));
    }

    /**
     * Generate a processing need from a specimen event.
     */
    @Operation(summary = "Generate a processing need from a specimen event")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Processing need generated."),
            @ApiResponse(responseCode = "404", description = "Specimen event not found.")
    })
    @PostMapping("/generate/from-event")
    public ResponseEntity<NeedResponse> generateNeedFromEvent(
            @RequestParam Long eventId,
            @RequestParam String reasonType) {

        return ResponseEntity.ok(
                needService.generateNeedFromEvent(eventId, reasonType)
        );
    }

    /**
     * Generate a processing need from an alert.
     */
    @Operation(summary = "Generate a processing need from an alert")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Processing need generated."),
            @ApiResponse(responseCode = "404", description = "Alert not found.")
    })
    @PostMapping("/generate/from-alert/{alertId}")
    public ResponseEntity<NeedResponse> generateNeedFromAlert(
            @PathVariable Long alertId) {

        return ResponseEntity.ok(
                needService.generateNeedFromAlert(alertId)
        );
    }

    /**
     * Get a processing need by ID.
     */
    @Operation(summary = "Get a processing need by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Processing need found."),
            @ApiResponse(responseCode = "404", description = "Processing need not found.")
    })
    @GetMapping("/{id}")
    public ResponseEntity<NeedResponse> getNeed(
            @PathVariable Long id) {

        return ResponseEntity.ok(needService.getNeedById(id));
    }

    /**
     * Search processing needs by specimen ID.
     */
    @Operation(summary = "Search processing needs by specimen ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Processing needs retrieved.")
    })
    @GetMapping("/search")
    public ResponseEntity<List<NeedResponse>> searchNeeds(
            @RequestParam Long specimenId) {

        return ResponseEntity.ok(
                needService.getNeedsBySpecimen(specimenId)
        );
    }

    /**
     * Send a processing need.
     */
    @Operation(summary = "Send a processing need")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Processing need sent."),
            @ApiResponse(responseCode = "404", description = "Processing need not found.")
    })
    @PostMapping("/{id}/send")
    public ResponseEntity<NeedResponse> sendNeed(
            @PathVariable Long id) {

        return ResponseEntity.ok(needService.sendNeed(id));
    }

    /**
     * Receive a processing need.
     */
    @Operation(summary = "Receive a processing need")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Processing need received."),
            @ApiResponse(responseCode = "404", description = "Processing need not found.")
    })
    @PostMapping("/{id}/receive")
    public ResponseEntity<NeedResponse> receiveNeed(
            @PathVariable Long id) {

        return ResponseEntity.ok(needService.receiveNeed(id));
    }

    /**
     * Assign a handler to a processing need.
     */
    @Operation(summary = "Assign a handler to a processing need")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Handler assigned successfully."),
            @ApiResponse(responseCode = "404", description = "Processing need not found.")
    })
    @PatchMapping("/{id}/handler")
    public ResponseEntity<NeedResponse> assignHandler(
            @PathVariable Long id,
            @RequestParam Long handlerId) {

        return ResponseEntity.ok(
                needService.assignHandler(id, handlerId)
        );
    }

    /**
     * Update the status of a processing need.
     */
    @Operation(summary = "Update the status of a processing need")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Processing need status updated."),
            @ApiResponse(responseCode = "404", description = "Processing need not found.")
    })
    @PatchMapping("/{id}/status")
    public ResponseEntity<NeedResponse> updateNeedStatus(
            @PathVariable Long id,
            @RequestParam String newStatus) {

        return ResponseEntity.ok(
                needService.updateNeedStatus(id, newStatus)
        );
    }

    /**
     * Complete a processing need.
     */
    @Operation(summary = "Complete a processing need")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Processing need completed."),
            @ApiResponse(responseCode = "404", description = "Processing need not found.")
    })
    @PostMapping("/{id}/complete")
    public ResponseEntity<NeedResponse> completeNeed(
            @PathVariable Long id,
            @RequestParam String handleResult) {

        return ResponseEntity.ok(
                needService.completeNeed(id, handleResult)
        );
    }
}
