package com.labtrack.sampletracking.dto.response;

import com.labtrack.sampletracking.model.LaboratoryArea;

import java.time.LocalDateTime;

public record LaboratoryAreaResponse(
        Long id,
        Long buildingId,
        String areaNo,
        String areaName,
        Integer floorNo,
        String description,
        boolean enabled,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static LaboratoryAreaResponse from(LaboratoryArea area) {
        return new LaboratoryAreaResponse(
                area.getId(),
                area.getBuilding().getId(),
                area.getAreaNo(),
                area.getAreaName(),
                area.getFloorNo(),
                area.getDescription(),
                area.isEnabled(),
                area.getCreatedAt(),
                area.getUpdatedAt()
        );
    }
}
