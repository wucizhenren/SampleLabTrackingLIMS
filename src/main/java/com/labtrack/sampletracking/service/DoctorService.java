
package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.model.Doctor;
import com.labtrack.sampletracking.repository.DoctorRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Doctor service.
 *
 * Responsible for:
 * 1. Creating doctor information.
 * 2. Retrieving doctor information.
 * 3. Searching doctors.
 * 4. Updating doctor information.
 */
@Service
@Transactional
public class DoctorService {

    private final DoctorRepository doctorRepository;

    public DoctorService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    /**
     * Create a new doctor.
     */
    public Doctor createDoctor(Doctor doctor) {

        if (doctor == null) {
            throw new IllegalArgumentException(
                    "Doctor cannot be null.");
        }

        if (doctor.getDoctorNo() == null
                || doctor.getDoctorNo().isBlank()) {
            throw new IllegalArgumentException(
                    "Doctor number cannot be empty.");
        }

        // Check whether the doctor number already exists.
        if (doctorRepository.findByDoctorNo(
                doctor.getDoctorNo()).isPresent()) {

            throw new IllegalArgumentException(
                    "Doctor number already exists: "
                            + doctor.getDoctorNo());
        }

        return doctorRepository.save(doctor);
    }

    /**
     * Get a doctor by ID.
     */
    @Transactional(readOnly = true)
    public Doctor getDoctorById(Long id) {

        return doctorRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Doctor not found with ID: " + id));
    }

    /**
     * Get all doctors.
     */
    @Transactional(readOnly = true)
    public List<Doctor> getAllDoctors() {

        return doctorRepository.findAll();
    }

    /**
     * Search doctors by name.
     */
    @Transactional(readOnly = true)
    public List<Doctor> searchDoctors(String doctorName) {

        if (doctorName == null || doctorName.isBlank()) {
            return getAllDoctors();
        }

        return doctorRepository.findByDoctorName(
                doctorName.trim());
    }

    /**
     * Update doctor information.
     */
    public Doctor updateDoctor(Long id, Doctor updatedDoctor) {

        if (updatedDoctor == null) {
            throw new IllegalArgumentException(
                    "Updated doctor information cannot be null.");
        }

        Doctor existingDoctor = getDoctorById(id);

        String newDoctorNo = updatedDoctor.getDoctorNo();

        if (newDoctorNo == null || newDoctorNo.isBlank()) {
            throw new IllegalArgumentException(
                    "Doctor number cannot be empty.");
        }

        // Check whether the new doctor number
        // belongs to another doctor.
        if (!existingDoctor.getDoctorNo().equals(newDoctorNo)) {

            if (doctorRepository.findByDoctorNo(
                    newDoctorNo).isPresent()) {

                throw new IllegalArgumentException(
                        "Doctor number already exists: "
                                + newDoctorNo);
            }
        }

        existingDoctor.setDoctorNo(newDoctorNo);
        existingDoctor.setDoctorName(
                updatedDoctor.getDoctorName());
        existingDoctor.setDepartment(
                updatedDoctor.getDepartment());
        existingDoctor.setTitle(
                updatedDoctor.getTitle());
        existingDoctor.setPhone(
                updatedDoctor.getPhone());
        existingDoctor.setEnabled(
                updatedDoctor.getEnabled());

        return doctorRepository.save(existingDoctor);
    }
}
