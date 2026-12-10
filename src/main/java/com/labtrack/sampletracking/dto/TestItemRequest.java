
package com.labtrack.sampletracking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO for creating or updating test item information.
 */
public class TestItemRequest {

    @NotBlank(message = "Item code is required")
    @Size(max = 64, message = "Item code must not exceed 64 characters")
    private String itemCode;

    @NotBlank(message = "Item name is required")
    @Size(max = 100, message = "Item name must not exceed 100 characters")
    private String itemName;

    @NotBlank(message = "Specimen type is required")
    @Size(max = 32, message = "Specimen type must not exceed 32 characters")
    private String specimenType;

    @Size(max = 64, message = "Container type must not exceed 64 characters")
    private String containerType;

    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    public TestItemRequest() {
    }

    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getSpecimenType() {
        return specimenType;
    }

    public void setSpecimenType(String specimenType) {
        this.specimenType = specimenType;
    }

    public String getContainerType() {
        return containerType;
    }

    public void setContainerType(String containerType) {
        this.containerType = containerType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
