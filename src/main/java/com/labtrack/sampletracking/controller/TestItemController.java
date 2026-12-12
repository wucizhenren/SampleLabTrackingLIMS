
package com.labtrack.sampletracking.controller;

import com.labtrack.sampletracking.dto.request.TestItemRequest;
import com.labtrack.sampletracking.dto.response.TestItemResponse;
import com.labtrack.sampletracking.service.TestItemService;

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
 * and delegates test-item-related operations to the service layer.
 */
@RestController
@RequestMapping("/api/testitems")
@Tag(name = "Test Items", description = "Operations for managing test items.")
public class TestItemController {

    private final TestItemService testItemService;

    public TestItemController(TestItemService testItemService) {
        this.testItemService = testItemService;
    }

    /**
     * Create a new test item.
     *
     * @param request Test item information received from the frontend.
     * @return HTTP 201 with the created TestItemResponse.
     */
    @Operation(summary = "Create a new test item")
    @PostMapping("/create")
    public ResponseEntity<TestItemResponse> createTestItem(
            @Valid @RequestBody TestItemRequest request) {

        TestItemResponse created = testItemService.createTestItem(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Get a specific test item by ID.
     *
     * @param id Test item ID.
     * @return TestItemResponse of the requested test item.
     */
    @Operation(summary = "Get a test item by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Test item found."),
            @ApiResponse(responseCode = "404", description = "No test item exists with that ID.")
    })
    @GetMapping("/gettestitem/{id}")
    public ResponseEntity<TestItemResponse> getTestItem(
            @PathVariable Long id) {

        return ResponseEntity.ok(testItemService.getTestItemById(id));
    }

    /**
     * Get all test items.
     *
     * @return List of TestItemResponse objects.
     */
    @Operation(summary = "List all test items")
    @GetMapping("/listtestitems")
    public ResponseEntity<List<TestItemResponse>> listTestItems() {

        return ResponseEntity.ok(testItemService.getAllTestItems());
    }

    /**
     * Search test items by name or specimen type.
     *
     * @param columnToSearch Search field: itemName or specimenType.
     * @param searchValue Value used for searching.
     * @return List of matching TestItemResponse objects.
     */
    @Operation(
            summary = "Search for test items",
            description = "Searches test items by item name or specimen type."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Test items successfully searched."),
            @ApiResponse(responseCode = "400", description = "Invalid search field.")
    })
    @GetMapping("/search")
    public ResponseEntity<List<TestItemResponse>> searchTestItems(
            @RequestParam String columnToSearch,
            @RequestParam String searchValue) {

        List<TestItemResponse> results;

        if ("itemName".equalsIgnoreCase(columnToSearch)) {
            results = testItemService.searchByName(searchValue);
        } else if ("specimenType".equalsIgnoreCase(columnToSearch)) {
            results = testItemService.searchBySpecimenType(searchValue);
        } else {
            throw new IllegalArgumentException(
                    "Invalid search field. Allowed fields: itemName, specimenType."
            );
        }

        return ResponseEntity.ok(results);
    }

    /**
     * Update an existing test item.
     *
     * @param id Test item ID.
     * @param request Updated test item information.
     * @return Updated TestItemResponse.
     */
    @Operation(summary = "Update test item information")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Test item successfully updated."),
            @ApiResponse(responseCode = "404", description = "No test item exists with that ID.")
    })
    @PutMapping("/updatetestitem/{id}")
    public ResponseEntity<TestItemResponse> updateTestItem(
            @PathVariable Long id,
            @Valid @RequestBody TestItemRequest request) {

        return ResponseEntity.ok(
                testItemService.updateTestItem(id, request)
        );
    }

    /**
     * Update the enabled status of a test item.
     *
     * @param id Test item ID.
     * @param request Updated test item information, including enabled status.
     * @return Updated TestItemResponse.
     */
    @Operation(summary = "Update test item enabled status")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Test item enabled status successfully updated."),
            @ApiResponse(responseCode = "404", description = "No test item exists with that ID.")
    })
    @PatchMapping("/updateenabled/{id}")
    public ResponseEntity<TestItemResponse> updateEnabled(
            @PathVariable Long id,
            @Valid @RequestBody TestItemRequest request) {

        return ResponseEntity.ok(
                testItemService.updateTestItem(id, request)
        );
    }
}
