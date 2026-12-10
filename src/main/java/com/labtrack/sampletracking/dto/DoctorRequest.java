
package com.labtrack.sampletracking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO for creating or updating doctor information.
 */
public class DoctorRequest {

    @NotBlank(message = "Doctor name is required")
    @Size(max = 50, message = "Doctor name must not exceed 50 characters")
    private String doctorName;

    @Size(max = 100, message = "Department must not exceed 100 characters")
    private String department;

    @Size(max = 50, message = "Title must not exceed 50 characters")
    private String title;

    @Pattern(
        regexp = "^$|^[0-9+\\-() ]{1,20}$",
        message = "Invalid phone number format"
    )
    private String phone;

    public DoctorRequest() {
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
