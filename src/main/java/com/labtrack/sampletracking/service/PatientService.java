
package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.dto.request.PatientRequest;
import com.labtrack.sampletracking.dto.response.PatientResponse;
import com.labtrack.sampletracking.model.Patient;
import com.labtrack.sampletracking.repository.PatientRepository;
import com.labtrack.sampletracking.util.NumberGenerator;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    /**
     * 创建患者。
     */
    public PatientResponse createPatient(PatientRequest request) {

        Patient patient = new Patient();

        patient.setPatientNo(NumberGenerator.generatePatientNo());
        patient.setPatientName(request.getPatientName());
        patient.setGender(request.getGender());
        patient.setBirthDate(request.getBirthDate());
        patient.setPhone(request.getPhone());

        Patient savedPatient = patientRepository.save(patient);

        return convertToPatientResponse(savedPatient);
    }

    /**
     * 根据 ID 查询患者。
     */
    @NotNull
    @Transactional(readOnly = true)
    public PatientResponse getPatientById(Long id) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Patient not found with ID: " + id));

        return convertToPatientResponse(patient);
    }

    /**
     * 查询所有患者。
     */
    @Transactional(readOnly = true)
    public List<PatientResponse> getAllPatients() {

        List<Patient> patients = patientRepository.findAll();

        return convertToPatientResponse(patients);
    }

    /**
     * 根据患者姓名搜索。
     */
    @Transactional(readOnly = true)
    public List<PatientResponse> searchPatients(String patientName) {

        if (patientName == null || patientName.trim().isEmpty()) {
            return getAllPatients();
        }

        List<Patient> patients =
                patientRepository.findByPatientName(patientName.trim());

        return convertToPatientResponse(patients);
    }

    /**
     * 更新患者信息。
     */
    public PatientResponse updatePatient(
            Long id,
            PatientRequest request) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Patient not found with ID: " + id));

        patient.setPatientName(request.getPatientName());
        patient.setGender(request.getGender());
        patient.setBirthDate(request.getBirthDate());
        patient.setPhone(request.getPhone());

        Patient updatedPatient = patientRepository.save(patient);

        return convertToPatientResponse(updatedPatient);
    }

    /**
     * 将 Patient 转换为 PatientResponse。
     */
    private PatientResponse convertToPatientResponse(Patient patient) {

        if (patient == null) {
            return null;
        }

        PatientResponse response = new PatientResponse();

        response.setId(patient.getId());
        response.setPatientNo(patient.getPatientNo());
        response.setPatientName(patient.getPatientName());
        response.setGender(patient.getGender());
        response.setBirthDate(patient.getBirthDate());
        response.setPhone(patient.getPhone());
        response.setCreatedAt(patient.getCreatedAt());

        return response;
    }

    /**
     * 将 Patient 列表转换为 PatientResponse 列表。
     */
    private List<PatientResponse> convertToPatientResponse(
            List<Patient> patients) {

        return patients.stream()
                .map(this::convertToPatientResponse)
                .collect(Collectors.toList());
    }
}
