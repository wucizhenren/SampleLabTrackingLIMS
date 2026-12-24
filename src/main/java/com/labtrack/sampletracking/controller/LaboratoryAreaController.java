package com.labtrack.sampletracking.controller;

import com.labtrack.sampletracking.dto.request.LaboratoryAreaRequest;
import com.labtrack.sampletracking.dto.response.LaboratoryAreaResponse;
import com.labtrack.sampletracking.service.LaboratoryAreaService;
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
@RequestMapping("/api/laboratory/areas")
@Tag(name = "Laboratory scene")
public class LaboratoryAreaController {

    private final LaboratoryAreaService service;

    public LaboratoryAreaController(LaboratoryAreaService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a laboratory area by ID")
    public LaboratoryAreaResponse get(@PathVariable("id") Long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a laboratory area")
    public LaboratoryAreaResponse create(@Valid @RequestBody LaboratoryAreaRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a laboratory area")
    public LaboratoryAreaResponse update(@PathVariable("id") Long id, @Valid @RequestBody LaboratoryAreaRequest request) {
        return service.update(id, request);
    }
}
