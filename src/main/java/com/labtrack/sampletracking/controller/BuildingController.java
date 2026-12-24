package com.labtrack.sampletracking.controller;

import com.labtrack.sampletracking.dto.request.BuildingRequest;
import com.labtrack.sampletracking.dto.response.BuildingResponse;
import com.labtrack.sampletracking.service.BuildingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/laboratory/buildings")
@Tag(name = "Laboratory scene")
public class BuildingController {

    private final BuildingService service;

    public BuildingController(BuildingService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a building by ID")
    public BuildingResponse get(@PathVariable("id") Long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a building")
    public BuildingResponse create(@Valid @RequestBody BuildingRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a building")
    public BuildingResponse update(@PathVariable("id") Long id, @Valid @RequestBody BuildingRequest request) {
        return service.update(id, request);
    }
}
