
package com.labtrack.sampletracking.controller;

import com.labtrack.sampletracking.dto.request.DoctorRequest;
import com.labtrack.sampletracking.dto.response.DoctorResponse;
import com.labtrack.sampletracking.service.DoctorService;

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
 * Controller class that receives API calls from the frontend
 * and delegates doctor-related operations to the service layer.
 */
@RestController
@RequestMapping("/api/doctors")
@Tag(name = "Doctors", description = "Operations for managing doctor information.")
public class DoctorController {

    private final DoctorService doctorService;

    /**
     * Constructor injection.
     */
    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    /**
     * Create a new doctor.
     *
     * @param request Doctor information received from the frontend.
     * @return HTTP 201 with the created DoctorResponse.
     */
    @Operation(
            summary = "Create a new doctor",
            description = "Creates a doctor record."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Doctor created successfully."),
            @ApiResponse(responseCode = "400", description = "Invalid doctor information.")
    })
    @PostMapping
    public ResponseEntity<DoctorResponse> createDoctor(
            @Valid @RequestBody DoctorRequest request) {

        DoctorResponse created = doctorService.createDoctor(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Get a specific doctor by ID.
     *
     * @param id Doctor ID.
     * @return DoctorResponse of the requested doctor.
     */
    @Operation(summary = "Get a doctor by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Doctor found."),
            @ApiResponse(responseCode = "404", description = "No doctor exists with that ID.")
    })
    @GetMapping("/{id}")
    public ResponseEntity<DoctorResponse> getDoctor(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                doctorService.getDoctorById(id)
        );
    }

    /**
     * Get all doctors.
     *
     * @return List of DoctorResponse objects.
     */
    @Operation(summary = "List all doctors")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Doctors retrieved successfully.")
    })
    @GetMapping
    public ResponseEntity<List<DoctorResponse>> listDoctors() {

        return ResponseEntity.ok(
                doctorService.getAllDoctors()
        );
    }

    /**
     * Search for doctors by name.
     *
     * @param doctorName Doctor name used for searching.
     * @return List of matching DoctorResponse objects.
     */
    @Operation(
            summary = "Search for doctors",
            description = "Searches doctors by doctor name."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Doctors successfully searched.")
    })
    @GetMapping("/search")
    public ResponseEntity<List<DoctorResponse>> searchDoctors(
            @RequestParam String doctorName) {

        return ResponseEntity.ok(
                doctorService.searchDoctors(doctorName)
        );
    }

    /**
     * Update an existing doctor's information.
     *
     * @param id Doctor ID.
     * @param request Updated doctor information.
     * @return Updated DoctorResponse.
     */
    @Operation(summary = "Update doctor information")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Doctor successfully updated."),
            @ApiResponse(responseCode = "400", description = "Invalid doctor information."),
            @ApiResponse(responseCode = "404", description = "No doctor exists with that ID.")
    })
    @PutMapping("/{id}")
    public ResponseEntity<DoctorResponse> updateDoctor(
            @PathVariable Long id,
            @Valid @RequestBody DoctorRequest request) {

        return ResponseEntity.ok(
                doctorService.updateDoctor(id, request)
        );
    }
}
