
package com.labtrack.sampletracking.controller;

import com.labtrack.sampletracking.dto.request.SpecimenRequest;
import com.labtrack.sampletracking.dto.request.SpecimenUpdateRequest;
import com.labtrack.sampletracking.dto.request.SpecimenStatusRequest;
import com.labtrack.sampletracking.dto.response.SpecimenResponse;
import com.labtrack.sampletracking.model.SpecimenOrderItem;
import com.labtrack.sampletracking.service.SpecimenService;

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
@RequestMapping("/api/specimens")
@Tag(name = "Specimens", description = "Operations for managing clinical specimens.")
public class SpecimeneEventController {

    private final SpecimenService specimenService;

    public SpecimenController(SpecimenService specimenService) {
        this.specimenService = specimenService;
    }

    /**
     * Create a new specimen.
     */
    @Operation(summary = "Create a new specimen")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Specimen created successfully.")
    })
    @PostMapping("/create")
    public ResponseEntity<SpecimenResponse> createSpecimen(
            @Valid @RequestBody SpecimenRequest request) {

        SpecimenResponse created = specimenService.createSpecimen(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Get a specimen by ID.
     */
    @Operation(summary = "Get a specimen by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Specimen found."),
        @ApiResponse(responseCode = "404", description = "Specimen not found.")
    })
    @GetMapping("/getspecimen/{id}")
    public ResponseEntity<SpecimenResponse> getSpecimen(
            @PathVariable Long id) {

        return ResponseEntity.ok(specimenService.getSpecimenById(id));
    }

    /**
     * Get a specimen by specimen number.
     */
    @Operation(summary = "Get a specimen by specimen number")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Specimen found."),
        @ApiResponse(responseCode = "404", description = "Specimen not found.")
    })
    @GetMapping("/getbyno/{specimenNo}")
    public ResponseEntity<SpecimenResponse> getSpecimenByNo(
            @PathVariable String specimenNo) {

        return ResponseEntity.ok(specimenService.getSpecimenByNo(specimenNo));
    }

    /**
     * List all specimens.
     */
    @Operation(summary = "List all specimens")
    @GetMapping("/listspecimens")
    public ResponseEntity<List<SpecimenResponse>> listSpecimens() {

        return ResponseEntity.ok(specimenService.getAllSpecimens());
    }

    /**
     * Search specimens by a specified field and value.
     */
    @Operation(summary = "Search specimens")
    @GetMapping("/search")
    public ResponseEntity<List<SpecimenResponse>> searchSpecimens(
            @RequestParam String columnToSearch,
            @RequestParam String searchValue) {

        return ResponseEntity.ok(
                specimenService.searchSpecimens(columnToSearch, searchValue));
    }

    /**
     * Update specimen information.
     */
    @Operation(summary = "Update specimen information")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Specimen updated successfully."),
        @ApiResponse(responseCode = "404", description = "Specimen not found.")
    })
    @PutMapping("/updatespecimen/{id}")
    public ResponseEntity<SpecimenResponse> updateSpecimen(
            @PathVariable Long id,
            @Valid @RequestBody SpecimenUpdateRequest request) {

        return ResponseEntity.ok(
                specimenService.updateSpecimenInfo(id, request));
    }

    /**
     * Update specimen lifecycle status.
     */
    @Operation(summary = "Update specimen lifecycle status")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Specimen status updated."),
        @ApiResponse(responseCode = "404", description = "Specimen not found.")
    })
    @PatchMapping("/updatestatus/{id}")
    public ResponseEntity<SpecimenResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody SpecimenStatusRequest request) {

        return ResponseEntity.ok(
                specimenService.updateSpecimenStatus(id, request));
    }

    /**
     * Update specimen quality status.
     */
    @Operation(summary = "Update specimen quality status")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Specimen quality status updated."),
        @ApiResponse(responseCode = "404", description = "Specimen not found.")
    })
    @PatchMapping("/updatequalitystatus/{id}")
    public ResponseEntity<SpecimenResponse> updateQualityStatus(
            @PathVariable Long id,
            @Valid @RequestBody SpecimenStatusRequest request) {

        return ResponseEntity.ok(
                specimenService.updateQualityStatus(id, request));
    }

    /**
     * Get order items associated with a specimen.
     */
    @Operation(summary = "Get order items associated with a specimen")
    @GetMapping("/{id}/orders")
    public ResponseEntity<List<SpecimenOrderItem>> getSpecimenOrders(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                specimenService.getSpecimenOrderItems(id));
    }
}
