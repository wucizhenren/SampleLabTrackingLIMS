
package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.dto.request.DoctorRequest;
import com.labtrack.sampletracking.dto.response.DoctorResponse;
import com.labtrack.sampletracking.model.Doctor;
import com.labtrack.sampletracking.repository.DoctorRepository;
import com.labtrack.sampletracking.util.NumberGenerator;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for all Doctor Operations.
 *
 * Responsible for creating, querying, searching
 * and updating doctor information.
 */
@Service
@Transactional
public class DoctorService {

    private final DoctorRepository doctorRepository;

    /**
     * Constructor injection.
     */
    public DoctorService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    /**
     * Create a new doctor.
     *
     * @param request Doctor information from controller
     * @return Created DoctorResponse object
     */
    public DoctorResponse createDoctor(DoctorRequest request) {

        Doctor doctor = new Doctor();

        doctor.setDoctorNo(NumberGenerator.generateDoctorNo());
        doctor.setDoctorName(request.getDoctorName());
        doctor.setDepartment(request.getDepartment());
        doctor.setTitle(request.getTitle());
        doctor.setPhone(request.getPhone());
        doctor.setEnabled(1);

        Doctor savedDoctor = doctorRepository.save(doctor);

        return convertToDoctorResponse(savedDoctor);
    }

    /**
     * Get a doctor by ID.
     *
     * @param id Doctor ID
     * @return DoctorResponse object
     */
    @NotNull
    @Transactional(readOnly = true)
    public DoctorResponse getDoctorById(Long id) {

        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Doctor not found with ID: " + id));

        return convertToDoctorResponse(doctor);
    }

    /**
     * Get all doctors.
     *
     * @return List of DoctorResponse objects
     */
    @Transactional(readOnly = true)
    public List<DoctorResponse> getAllDoctors() {

        List<Doctor> doctors = doctorRepository.findAll();

        return convertToDoctorResponse(doctors);
    }

    /**
     * Search doctors by name.
     *
     * @param doctorName Doctor name to search
     * @return List of matching DoctorResponse objects
     */
    @Transactional(readOnly = true)
    public List<DoctorResponse> searchDoctors(String doctorName) {

        if (doctorName == null || doctorName.trim().isEmpty()) {
            return getAllDoctors();
        }

        List<Doctor> doctors =
                doctorRepository.findByDoctorName(doctorName.trim());

        return convertToDoctorResponse(doctors);
    }

    /**
     * Update doctor information.
     *
     * @param id Doctor ID
     * @param request Updated doctor information
     * @return Updated DoctorResponse object
     */
    public DoctorResponse updateDoctor(
            Long id,
            DoctorRequest request) {

        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Doctor not found with ID: " + id));

        doctor.setDoctorName(request.getDoctorName());
        doctor.setDepartment(request.getDepartment());
        doctor.setTitle(request.getTitle());
        doctor.setPhone(request.getPhone());

        Doctor updatedDoctor = doctorRepository.save(doctor);

        return convertToDoctorResponse(updatedDoctor);
    }

    /**
     * Convert one Doctor object to DoctorResponse.
     *
     * @param doctor Doctor entity
     * @return DoctorResponse object
     */
    private DoctorResponse convertToDoctorResponse(Doctor doctor) {

        if (doctor == null) {
            return null;
        }

        DoctorResponse response = new DoctorResponse();

        response.setId(doctor.getId());
        response.setDoctorNo(doctor.getDoctorNo());
        response.setDoctorName(doctor.getDoctorName());
        response.setDepartment(doctor.getDepartment());
        response.setTitle(doctor.getTitle());
        response.setPhone(doctor.getPhone());
        response.setEnabled(
                doctor.getEnabled() != null
                        && doctor.getEnabled() == 1
        );
        response.setCreatedAt(doctor.getCreatedAt());

        return response;
    }

    /**
     * Convert a list of Doctor objects to DoctorResponse objects.
     *
     * @param doctors List of Doctor entities
     * @return List of DoctorResponse objects
     */
    private List<DoctorResponse> convertToDoctorResponse(
            List<Doctor> doctors) {

        return doctors.stream()
                .map(this::convertToDoctorResponse)
                .collect(Collectors.toList());
    }
}
