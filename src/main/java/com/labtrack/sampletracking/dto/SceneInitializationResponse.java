package com.labtrack.sampletracking.dto.response;

import java.util.List;

public record SceneInitializationResponse(
        List<BuildingResponse> buildings,
        List<LaboratoryAreaResponse> areas,
        List<SceneNodeResponse> nodes
) {
}
