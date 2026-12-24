package com.labtrack.sampletracking.controller;

import com.labtrack.sampletracking.dto.response.SceneInitializationResponse;
import com.labtrack.sampletracking.service.LaboratorySceneService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/laboratory/scene")
@Tag(name = "Laboratory scene")
public class LaboratorySceneController {

    private final LaboratorySceneService service;

    public LaboratorySceneController(LaboratorySceneService service) {
        this.service = service;
    }

    @GetMapping("/init")
    @Operation(summary = "Get the enabled buildings, areas and nodes for scene initialization")
    public SceneInitializationResponse initialize() {
        return service.initialize();
    }
}
