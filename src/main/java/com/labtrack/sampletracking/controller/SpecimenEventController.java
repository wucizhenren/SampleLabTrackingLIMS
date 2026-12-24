
package com.labtrack.sampletracking.controller;

import com.labtrack.sampletracking.Exceptions.InvalidStateTransitionException;
import com.labtrack.sampletracking.dto.response.SpecimenEventResponse;
import com.labtrack.sampletracking.dto.response.SpecimenTrajectoryResponse;
import com.labtrack.sampletracking.service.SpecimenEventService;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Controller class that handles specimen lifecycle event requests
 * and delegates business operations to SpecimenEventService.
 */
@RestController
@RequestMapping("/api/specimen-events")
@Validated
@Tag(
        name = "Specimen Events",
        description = "Operations for managing specimen lifecycle events."
)
public class SpecimenEventController {

    private final SpecimenEventService specimenEventService;

    public SpecimenEventController(
            SpecimenEventService specimenEventService) {
        this.specimenEventService = specimenEventService;
    }

    /**
     * Create a specimen lifecycle event.
     *
     * @param specimenId Specimen ID.
     * @param eventType Event type.
     * @param fromStatus Previous specimen status.
     * @param toStatus New specimen status.
     * @param operatorId Operator ID.
     * @param eventTime Event time.
     * @param location Event location.
     * @param description Event description.
     * @param extraData Additional event data.
     * @param fromNodeId Optional origin scene node ID.
     * @param toNodeId Optional destination scene node ID.
     * @return Created specimen event.
     */
    @Operation(
            summary = "Create a specimen event",
            description = "Records a supplemental event. Use the specimen status API for lifecycle transitions."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Specimen event successfully created."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid event information."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Specimen not found."
            )
    })
    @PostMapping("/create")
    public ResponseEntity<SpecimenEventResponse> createEvent(
            @RequestParam @NotNull Long specimenId,
            @RequestParam @NotBlank @Size(max = 64) String eventType,
            @RequestParam(required = false) String fromStatus,
            @RequestParam(required = false) String toStatus,
            @RequestParam @Positive Long operatorId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime eventTime,
            @RequestParam(required = false) @Size(max = 128) String location,
            @RequestParam(required = false) @Size(max = 500) String description,
            @RequestParam(required = false) String extraData,
            @RequestParam(required = false) @Positive Long fromNodeId,
            @RequestParam(required = false) @Positive Long toNodeId) {

        if (SpecimenEventService.STATUS_CHANGED.equalsIgnoreCase(eventType.trim())
                || fromStatus != null || toStatus != null) {
            throw new InvalidStateTransitionException(
                    "Use the specimen status API to record a lifecycle transition.");
        }

        SpecimenEventResponse created =
                specimenEventService.recordEvent(
                        specimenId,
                        eventType,
                        fromStatus,
                        toStatus,
                        operatorId,
                        eventTime,
                        location,
                        description,
                        extraData,
                        fromNodeId,
                        toNodeId
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(created);
    }

    /**
     * Get a specimen event by ID.
     *
     * @param eventId Event ID.
     * @return Specimen event information.
     */
    @Operation(summary = "Get a specimen event by ID")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Specimen event found."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Specimen event not found."
            )
    })
    @GetMapping("/getevent/{eventId}")
    public ResponseEntity<SpecimenEventResponse> getEvent(
            @PathVariable Long eventId) {

        return ResponseEntity.ok(
                specimenEventService.getEventById(eventId)
        );
    }

    /**
     * Get all lifecycle events belonging to a specimen.
     *
     * @param specimenId Specimen ID.
     * @return List of specimen events.
     */
    @Operation(
            summary = "Get events by specimen ID",
            description = "Retrieves all lifecycle events of a specified specimen."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Specimen events successfully retrieved."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Specimen not found."
            )
    })
    @GetMapping("/byspecimen/{specimenId}")
    public ResponseEntity<List<SpecimenEventResponse>> getSpecimenEvents(
            @PathVariable Long specimenId) {

        return ResponseEntity.ok(
                specimenEventService.getEventsBySpecimenId(specimenId)
        );
    }

    /**
     * Get specimen events by event type.
     *
     * @param eventType Event type.
     * @return List of matching events.
     */
    @Operation(summary = "Get specimen events by event type")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Events successfully retrieved."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid event type."
            )
    })
    @GetMapping("/bytype")
    public ResponseEntity<List<SpecimenEventResponse>> getEventsByType(
            @RequestParam @NotBlank String eventType) {

        return ResponseEntity.ok(
                specimenEventService.getEventsByType(eventType)
        );
    }

    /**
     * Get specimen events within a specified time range.
     *
     * @param startTime Start of the time range.
     * @param endTime End of the time range.
     * @return List of events within the time range.
     */
    @Operation(
            summary = "Get specimen events by time range",
            description = "Retrieves events between the specified start and end times."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Events successfully retrieved."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid time range."
            )
    })
    @GetMapping("/bytime")
    public ResponseEntity<List<SpecimenEventResponse>> getEventsByTime(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startTime,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endTime) {

        return ResponseEntity.ok(
                specimenEventService.getEventsByTimeRange(
                        startTime,
                        endTime
                )
        );
    }

    /**
     * Get the complete lifecycle trajectory of a specimen.
     *
     * @param specimenId Specimen ID.
     * @return Complete specimen trajectory.
     */
    @Operation(
            summary = "Get specimen lifecycle trajectory",
            description = "Retrieves specimen information and all its lifecycle events."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Specimen trajectory successfully retrieved."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Specimen not found."
            )
    })
    @GetMapping("/trajectory/{specimenId}")
    public ResponseEntity<SpecimenTrajectoryResponse> getSpecimenTrajectory(
            @PathVariable Long specimenId) {

        return ResponseEntity.ok(
                specimenEventService.getSpecimenTrajectory(specimenId)
        );
    }
}
