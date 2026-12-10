
package com.labtrack.sampletracking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

import jakarta.validation.constraints.PastOrPresent;

/**
 * DTO for creating or updating patient information.
 */
public class PatientRequest {

    @NotBlank(message = "Patient name is required")
    @Size(max = 50, message = "Patient name must not exceed 50 characters")
    private String patientName;

    @Size(max = 10, message = "Gender must not exceed 10 characters")
    private String gender;

    @PastOrPresent(message = "Birth date cannot be in the future")
    private LocalDate birthDate;

    @Pattern(
        regexp = "^$|^[0-9+\\-() ]{1,20}$",
        message = "Invalid phone number format"
    )
    private String phone;

    public PatientRequest() {
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
