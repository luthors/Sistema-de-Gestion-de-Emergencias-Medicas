package com.emergency.system.service;

import com.emergency.system.model.dto.PatientDTO;
import com.emergency.system.model.entity.Patient;
import com.emergency.system.repository.PatientRepository;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para gestión de Pacientes.
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PatientService {

    private final PatientRepository patientRepository;

    @Transactional(readOnly = true)
    public PatientDTO getPatientById(@NonNull Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Paciente no encontrado: " + id));
        return mapToDTO(patient);
    }

    @Transactional(readOnly = true)
    public List<PatientDTO> searchPatients(@NonNull String searchTerm) {
        return patientRepository.searchByName(searchTerm)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private PatientDTO mapToDTO(Patient patient) {
        return PatientDTO.builder()
                .id(patient.getId())
                .firstName(patient.getFirstName())
                .lastName(patient.getLastName())
                .fullName(patient.getFullName())
                .identificationNumber(patient.getIdentificationNumber())
                .dateOfBirth(patient.getDateOfBirth())
                .age(patient.getAge())
                .gender(patient.getGender() != null ? patient.getGender().name() : null)
                .bloodType(patient.getBloodType())
                .allergies(patient.getAllergies())
                .medicalConditions(patient.getMedicalConditions())
                .phone(patient.getPhone())
                .createdAt(patient.getCreatedAt())
                .build();
    }
}
