
package com.labtrack.sampletracking.controller;

import com.labtrack.sampletracking.dto.request.PatientRequest;
import com.labtrack.sampletracking.dto.response.PatientResponse;
import com.labtrack.sampletracking.service.PatientService;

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
 * and delegates patient-related operations to the service layer.
 */
@RestController
@RequestMapping("/api/patients")
@Tag(name = "Patients", description = "Operations for managing patient information.")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    /**
     * Create a new patient.
     *
     * @param request Patient information received from the frontend.
     * @return HTTP 201 with the created PatientResponse.
     */
    @Operation(
            summary = "Create a new patient",
            description = "Creates a patient record."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Patient successfully created."),
            @ApiResponse(responseCode = "400", description = "Invalid patient information.")
    })
    @PostMapping("/create")
    public ResponseEntity<PatientResponse> createPatient(
            @Valid @RequestBody PatientRequest request) {

        PatientResponse created = patientService.createPatient(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Get a specific patient by ID.
     *
     * @param id Patient ID.
     * @return PatientResponse of the requested patient.
     */
    @Operation(summary = "Get a patient by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Patient found."),
            @ApiResponse(responseCode = "404", description = "No patient exists with that ID.")
    })
    @GetMapping("/getpatient/{id}")
    public ResponseEntity<PatientResponse> getPatient(
            @PathVariable Long id) {

        return ResponseEntity.ok(patientService.getPatientById(id));
    }

    /**
     * Get all patients.
     *
     * @return List of PatientResponse objects.
     */
    @Operation(summary = "List all patients")
    @GetMapping("/listpatients")
    public ResponseEntity<List<PatientResponse>> listPatients() {

        return ResponseEntity.ok(patientService.getAllPatients());
    }

    /**
     * Search patients using a specific column and search value.
     *
     * @param columnToSearch Column to search.
     * @param searchValue Value used for searching.
     * @return List of matching PatientResponse objects.
     */
    @Operation(
            summary = "Search for patients",
            description = "Searches patients using a specified column and value."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Patients successfully searched."),
            @ApiResponse(responseCode = "400", description = "Invalid search parameters.")
    })
    @GetMapping("/search")
    public ResponseEntity<List<PatientResponse>> searchPatients(
            @RequestParam String columnToSearch,
            @RequestParam String searchValue) {

        return ResponseEntity.ok(
                patientService.searchPatients(columnToSearch, searchValue)
        );
    }

    /**
     * Update an existing patient's information.
     *
     * @param id Patient ID.
     * @param request Updated patient information.
     * @return Updated PatientResponse.
     */
    @Operation(summary = "Update patient information")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Patient successfully updated."),
            @ApiResponse(responseCode = "400", description = "Invalid patient information."),
            @ApiResponse(responseCode = "404", description = "No patient exists with that ID.")
    })
    @PutMapping("/updatepatient/{id}")
    public ResponseEntity<PatientResponse> updatePatient(
            @PathVariable Long id,
            @Valid @RequestBody PatientRequest request) {

        return ResponseEntity.ok(
                patientService.updatePatient(id, request)
        );
    }
}
