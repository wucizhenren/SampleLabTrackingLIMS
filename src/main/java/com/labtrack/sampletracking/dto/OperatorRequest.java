
package com.labtrack.sampletracking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO for creating or updating operator information.
 */
public class OperatorRequest {

    @NotBlank(message = "Operator name is required")
    @Size(max = 50, message = "Operator name must not exceed 50 characters")
    private String operatorName;

    @Size(max = 100, message = "Department must not exceed 100 characters")
    private String department;

    @Size(max = 32, message = "Role must not exceed 32 characters")
    private String role;

    @Pattern(
        regexp = "^$|^[0-9+\\-() ]{1,20}$",
        message = "Invalid phone number format"
    )
    private String phone;

    public OperatorRequest() {
    }

    public String getOperatorName() {
        return operatorName;
    }

    public void setOperatorName(String operatorName) {
        this.operatorName = operatorName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
