
package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.model.Patient;
import com.labtrack.sampletracking.repository.PatientRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    /**
     * 创建患者
     */
    public Patient createPatient(Patient patient) {

        if (patient == null) {
            throw new IllegalArgumentException("Patient cannot be null");
        }

        if (patient.getPatientNo() == null ||
                patient.getPatientNo().isBlank()) {
            throw new IllegalArgumentException(
                    "Patient number cannot be empty");
        }

        if (patient.getPatientName() == null ||
                patient.getPatientName().isBlank()) {
            throw new IllegalArgumentException(
                    "Patient name cannot be empty");
        }

        if (patientRepository.findByPatientNo(
                patient.getPatientNo()).isPresent()) {
            throw new IllegalArgumentException(
                    "Patient number already exists: "
                            + patient.getPatientNo());
        }

        return patientRepository.save(patient);
    }

    /**
     * 根据 ID 查询患者
     */
    @Transactional(readOnly = true)
    public Patient getPatientById(Long id) {

        return patientRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Patient not found: " + id));
    }

    /**
     * 查询全部患者
     */
    @Transactional(readOnly = true)
    public List<Patient> getAllPatients() {

        return patientRepository.findAll();
    }

    /**
     * 根据姓名搜索患者
     */
    @Transactional(readOnly = true)
    public List<Patient> searchPatients(String patientName) {

        if (patientName == null || patientName.isBlank()) {
            return getAllPatients();
        }

        return patientRepository.findByPatientName(
                patientName.trim());
    }

    /**
     * 更新患者信息
     */
    public Patient updatePatient(
            Long id,
            Patient updatedPatient) {

        if (updatedPatient == null) {
            throw new IllegalArgumentException(
                    "Updated patient cannot be null");
        }

        Patient existingPatient = getPatientById(id);

        String newPatientNo = updatedPatient.getPatientNo();

        if (newPatientNo == null || newPatientNo.isBlank()) {
            throw new IllegalArgumentException(
                    "Patient number cannot be empty");
        }

        if (!existingPatient.getPatientNo().equals(newPatientNo)
                && patientRepository.findByPatientNo(
                        newPatientNo).isPresent()) {
            throw new IllegalArgumentException(
                    "Patient number already exists: " + newPatientNo);
        }

        existingPatient.setPatientNo(newPatientNo);
        existingPatient.setPatientName(
                updatedPatient.getPatientName());
        existingPatient.setGender(updatedPatient.getGender());
        existingPatient.setBirthDate(updatedPatient.getBirthDate());
        existingPatient.setPhone(updatedPatient.getPhone());

        return patientRepository.save(existingPatient);
    }
}
