
package com.labtrack.sampletracking.controller;

import com.labtrack.sampletracking.dto.request.SpecimenRequest;
import com.labtrack.sampletracking.dto.request.SpecimenStatusRequest;
import com.labtrack.sampletracking.dto.request.SpecimenUpdateRequest;
import com.labtrack.sampletracking.dto.response.SpecimenResponse;
import com.labtrack.sampletracking.service.SpecimenService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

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
 * Controller class that handles specimen-related API requests
 * and delegates business operations to SpecimenService.
 */
@RestController
@RequestMapping("/api/specimens")
@Validated
@Tag(
        name = "Specimens",
        description = "Operations for managing specimens."
)
public class SpecimenController {

    private final SpecimenService specimenService;

    public SpecimenController(SpecimenService specimenService) {
        this.specimenService = specimenService;
    }

    /**
     * Create a new specimen.
     *
     * @param request Specimen creation information.
     * @return HTTP 201 with the created SpecimenResponse.
     */
    @Operation(
            summary = "Create a new specimen",
            description = "Creates a specimen and optionally links order items."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Specimen successfully created."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid specimen information."
            )
    })
    @PostMapping("/create")
    public ResponseEntity<SpecimenResponse> createSpecimen(
            @Valid @RequestBody SpecimenRequest request) {

        SpecimenResponse created =
                specimenService.createSpecimen(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(created);
    }

    /**
     * Get a specimen by ID.
     *
     * @param id Specimen ID.
     * @return Specimen information.
     */
    @Operation(summary = "Get a specimen by ID")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Specimen found."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No specimen exists with that ID."
            )
    })
    @GetMapping("/getspecimen/{id}")
    public ResponseEntity<SpecimenResponse> getSpecimen(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                specimenService.getSpecimenById(id)
        );
    }

    /**
     * Get a specimen by specimen number.
     *
     * @param specimenNo Specimen number.
     * @return Specimen information.
     */
    @Operation(summary = "Get a specimen by specimen number")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Specimen found."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No specimen exists with that number."
            )
    })
    @GetMapping("/getspecimenbyno/{specimenNo}")
    public ResponseEntity<SpecimenResponse> getSpecimenByNo(
            @PathVariable String specimenNo) {

        return ResponseEntity.ok(
                specimenService.getSpecimenByNo(specimenNo)
        );
    }

    /**
     * Get all specimens.
     *
     * @return List of SpecimenResponse objects.
     */
    @Operation(summary = "List all specimens")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Specimens successfully retrieved."
            )
    })
    @GetMapping("/listspecimens")
    public ResponseEntity<List<SpecimenResponse>> listSpecimens() {

        return ResponseEntity.ok(
                specimenService.getAllSpecimens()
        );
    }

    /**
     * Search specimens by patient ID, current status or specimen type.
     *
     * @param patientId Patient ID.
     * @param currentStatus Current specimen status.
     * @param specimenType Specimen type.
     * @return List of matching specimens.
     */
    @Operation(
            summary = "Search specimens",
            description = "Searches specimens using patient ID, current status and specimen type."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Specimens successfully searched."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid search parameters."
            )
    })
    @GetMapping("/search")
    public ResponseEntity<List<SpecimenResponse>> searchSpecimens(
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) String currentStatus,
            @RequestParam(required = false) String specimenType) {

        return ResponseEntity.ok(
                specimenService.searchSpecimens(
                        patientId,
                        currentStatus,
                        specimenType
                )
        );
    }

    /**
     * Update basic specimen information.
     *
     * @param id Specimen ID.
     * @param request Updated specimen information.
     * @return Updated SpecimenResponse.
     */
    @Operation(summary = "Update specimen information",
            description = "Omit currentNodeId to keep the existing node or send null to clear it.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Specimen successfully updated."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid specimen information."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No specimen exists with that ID."
            )
    })
    @PutMapping("/updatespecimen/{id}")
    public ResponseEntity<SpecimenResponse> updateSpecimen(
            @PathVariable Long id,
            @Valid @RequestBody SpecimenUpdateRequest request) {

        return ResponseEntity.ok(
                specimenService.updateSpecimenInfo(id, request)
        );
    }

    /**
     * Update specimen lifecycle status.
     *
     * @param id Specimen ID.
     * @param request Status update information.
     * @return Updated SpecimenResponse.
     */
    @Operation(summary = "Update specimen lifecycle status",
            description = "When toNodeId is provided, the status update moves the specimen to that node "
                    + "and records its previous node and destination in the event.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Specimen status successfully updated."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid status transition."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No specimen exists with that ID."
            )
    })
    @PatchMapping("/updatestatus/{id}")
    public ResponseEntity<SpecimenResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody SpecimenStatusRequest request) {

        return ResponseEntity.ok(
                specimenService.updateSpecimenStatus(id, request)
        );
    }

    /**
     * Update specimen quality status.
     *
     * @param id Specimen ID.
     * @param qualityStatus New quality status.
     * @return Updated SpecimenResponse.
     */
    @Operation(summary = "Update specimen quality status")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Specimen quality status successfully updated."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid quality status."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No specimen exists with that ID."
            )
    })
    @PatchMapping("/updatequalitystatus/{id}")
    public ResponseEntity<SpecimenResponse> updateQualityStatus(
            @PathVariable Long id,
            @RequestParam @NotBlank String qualityStatus) {

        return ResponseEntity.ok(
                specimenService.updateQualityStatus(id, qualityStatus)
        );
    }
}
