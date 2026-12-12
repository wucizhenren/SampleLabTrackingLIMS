
package com.labtrack.sampletracking.controller;

import com.labtrack.sampletracking.dto.request.OperatorRequest;
import com.labtrack.sampletracking.dto.response.OperatorResponse;
import com.labtrack.sampletracking.service.OperatorService;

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
 * Controller class that receives the API calls from the frontend
 * and delegates operator-related operations to the service layer.
 */
@RestController
@RequestMapping("/api/operators")
@Tag(name = "Operators", description = "Operations for managing operator information.")
public class OperatorController {

    private final OperatorService operatorService;

    public OperatorController(OperatorService operatorService) {
        this.operatorService = operatorService;
    }

    /**
     * Create a new operator.
     *
     * @param request Operator information received from the frontend.
     * @return HTTP 201 with the created OperatorResponse.
     */
    @Operation(
            summary = "Create a new operator",
            description = "Creates an operator record."
    )
    @PostMapping("/create")
    public ResponseEntity<OperatorResponse> createOperator(
            @Valid @RequestBody OperatorRequest request) {

        OperatorResponse created = operatorService.createOperator(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Get a specific operator by ID.
     *
     * @param id Operator ID that needs to be returned.
     * @return OperatorResponse of the requested operator.
     */
    @Operation(summary = "Get an operator by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operator found."),
            @ApiResponse(responseCode = "404", description = "No operator exists with that ID.")
    })
    @GetMapping("/getoperator/{id}")
    public ResponseEntity<OperatorResponse> getOperator(
            @PathVariable Long id) {

        return ResponseEntity.ok(operatorService.getOperatorById(id));
    }

    /**
     * Get all operators available in the database.
     *
     * @return List of OperatorResponse objects.
     */
    @Operation(summary = "List all operators")
    @GetMapping("/listoperators")
    public ResponseEntity<List<OperatorResponse>> listOperators() {

        return ResponseEntity.ok(operatorService.getAllOperators());
    }

    /**
     * Search for an operator using a specific column and value.
     *
     * @param columnToSearch Column name that needs to be searched.
     * @param searchValue Value against which the search happens.
     * @return List of matching OperatorResponse objects.
     */
    @Operation(
            summary = "Search for operators",
            description = "Searches operators using a specific column and value."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operators successfully searched."),
            @ApiResponse(responseCode = "403", description = "Invalid search column.")
    })
    @GetMapping("/search")
    public ResponseEntity<List<OperatorResponse>> searchOperators(
            @RequestParam String columnToSearch,
            @RequestParam String searchValue) {

        return ResponseEntity.ok(
                operatorService.searchOperators(columnToSearch, searchValue)
        );
    }

    /**
     * Update an existing operator's information.
     *
     * @param id Operator ID.
     * @param request Updated operator information.
     * @return Updated OperatorResponse.
     */
    @Operation(summary = "Update operator information")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operator successfully updated."),
            @ApiResponse(responseCode = "404", description = "No operator exists with that ID.")
    })
    @PutMapping("/updateoperator/{id}")
    public ResponseEntity<OperatorResponse> updateOperator(
            @PathVariable Long id,
            @Valid @RequestBody OperatorRequest request) {

        return ResponseEntity.ok(
                operatorService.updateOperator(id, request)
        );
    }
}
