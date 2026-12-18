
package com.labtrack.sampletracking.controller;

import com.labtrack.sampletracking.dto.request.TestItemRequest;
import com.labtrack.sampletracking.dto.response.TestItemResponse;
import com.labtrack.sampletracking.service.TestItemService;

import jakarta.validation.Valid;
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
 * Controller class that handles test item-related API requests
 * and delegates business operations to TestItemService.
 */
@RestController
@RequestMapping("/api/test-items")
@Validated
@Tag(
        name = "Test Items",
        description = "Operations for managing laboratory test items."
)
public class TestItemController {

    private final TestItemService testItemService;

    public TestItemController(TestItemService testItemService) {
        this.testItemService = testItemService;
    }

    /**
     * Create a new test item.
     *
     * @param request Test item creation information.
     * @return Created TestItemResponse.
     */
    @Operation(
            summary = "Create a test item",
            description = "Creates a new laboratory test item."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Test item successfully created."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid test item information."
            )
    })
    @PostMapping("/create")
    public ResponseEntity<TestItemResponse> createTestItem(
            @Valid @RequestBody TestItemRequest request) {

        TestItemResponse created =
                testItemService.createTestItem(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(created);
    }

    /**
     * Get a test item by ID.
     *
     * @param id Test item ID.
     * @return Test item information.
     */
    @Operation(summary = "Get a test item by ID")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Test item found."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Test item not found."
            )
    })
    @GetMapping("/gettestitem/{id}")
    public ResponseEntity<TestItemResponse> getTestItem(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                testItemService.getTestItemById(id)
        );
    }

    /**
     * Get all test items.
     *
     * @return List of test items.
     */
    @Operation(summary = "List all test items")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Test items successfully retrieved."
            )
    })
    @GetMapping("/listtestitems")
    public ResponseEntity<List<TestItemResponse>> listTestItems() {

        return ResponseEntity.ok(
                testItemService.getAllTestItems()
        );
    }

    /**
     * Search test items by name or specimen type.
     *
     * @param itemName Test item name.
     * @param specimenType Specimen type.
     * @return List of matching test items.
     */
    @Operation(
            summary = "Search test items",
            description = "Searches test items by name or specimen type. "
                    + "Only one search parameter should be provided."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Test items successfully searched."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid search parameters."
            )
    })
    @GetMapping("/search")
    public ResponseEntity<List<TestItemResponse>> searchTestItems(
            @RequestParam(required = false) String itemName,
            @RequestParam(required = false) String specimenType) {

        if (itemName != null && specimenType != null) {
            return ResponseEntity.badRequest().build();
        }

        if (specimenType != null) {
            return ResponseEntity.ok(
                    testItemService.searchBySpecimenType(specimenType)
            );
        }

        return ResponseEntity.ok(
                testItemService.searchByName(itemName)
        );
    }

    /**
     * Update test item information.
     *
     * @param id Test item ID.
     * @param request Updated test item information.
     * @return Updated TestItemResponse.
     */
    @Operation(summary = "Update test item information")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Test item successfully updated."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid test item information."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Test item not found."
            )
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
     * @param enabled New enabled status.
     * @return Updated TestItemResponse.
     */
    @Operation(
            summary = "Update test item enabled status",
            description = "Enables or disables a laboratory test item."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Test item enabled status successfully updated."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid enabled status."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Test item not found."
            )
    })
    @PatchMapping("/updateenabled/{id}")
    public ResponseEntity<TestItemResponse> updateEnabled(
            @PathVariable Long id,
            @RequestParam @NotNull Boolean enabled) {

        return ResponseEntity.ok(
                testItemService.updateEnabled(id, enabled)
        );
    }
}
