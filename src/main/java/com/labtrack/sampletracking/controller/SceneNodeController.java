package com.labtrack.sampletracking.controller;

import com.labtrack.sampletracking.dto.request.SceneNodeRequest;
import com.labtrack.sampletracking.dto.response.SceneNodeResponse;
import com.labtrack.sampletracking.service.SceneNodeService;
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
@RequestMapping("/api/laboratory/nodes")
@Tag(name = "Laboratory scene")
public class SceneNodeController {

    private final SceneNodeService service;

    public SceneNodeController(SceneNodeService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a scene node by ID")
    public SceneNodeResponse get(@PathVariable("id") Long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a scene node")
    public SceneNodeResponse create(@Valid @RequestBody SceneNodeRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a scene node")
    public SceneNodeResponse update(@PathVariable("id") Long id, @Valid @RequestBody SceneNodeRequest request) {
        return service.update(id, request);
    }
}
