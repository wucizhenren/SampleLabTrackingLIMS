package com.labtrack.sampletracking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record LaboratoryAreaRequest(
        @NotNull @Positive Long buildingId,
        @NotBlank @Size(max = 64) String areaNo,
        @NotBlank @Size(max = 100) String areaName,
        Integer floorNo,
        @Size(max = 500) String description,
        Boolean enabled
) {
}
