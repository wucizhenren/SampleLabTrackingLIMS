package com.labtrack.sampletracking.dto.response;

import com.labtrack.sampletracking.model.Building;

import java.time.LocalDateTime;

public record BuildingResponse(
        Long id,
        String buildingNo,
        String buildingName,
        String buildingType,
        String description,
        boolean enabled,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static BuildingResponse from(Building building) {
        return new BuildingResponse(
                building.getId(),
                building.getBuildingNo(),
                building.getBuildingName(),
                building.getBuildingType(),
                building.getDescription(),
                building.isEnabled(),
                building.getCreatedAt(),
                building.getUpdatedAt()
        );
    }
}
