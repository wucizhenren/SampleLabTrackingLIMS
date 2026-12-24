package com.labtrack.sampletracking.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record SceneNodeRequest(
        @NotNull @Positive Long areaId,
        @NotBlank @Size(max = 64) String nodeNo,
        @NotBlank @Size(max = 100) String nodeName,
        @NotBlank @Size(max = 32) String nodeType,
        @NotNull @Digits(integer = 8, fraction = 4) BigDecimal posX,
        @NotNull @Digits(integer = 8, fraction = 4) BigDecimal posY,
        @NotNull @Digits(integer = 8, fraction = 4) BigDecimal posZ,
        @Size(max = 100) String modelKey,
        @Size(max = 500) String description,
        Boolean enabled
) {
}
