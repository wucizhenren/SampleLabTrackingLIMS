package com.labtrack.sampletracking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BuildingRequest(
        @NotBlank @Size(max = 64) String buildingNo,
        @NotBlank @Size(max = 100) String buildingName,
        @Size(max = 32) String buildingType,
        @Size(max = 500) String description,
        Boolean enabled
) {
}
