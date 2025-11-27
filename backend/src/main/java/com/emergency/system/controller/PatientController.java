package com.emergency.system.controller;

import com.emergency.system.model.dto.PatientDTO;
import com.emergency.system.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para gestión de Pacientes.
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@RestController
@RequestMapping("/api/v1/patients")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Patients", description = "API para gestión de pacientes")
public class PatientController {

    private final PatientService patientService;

    @GetMapping("/{id}")
    @Operation(summary = "Obtener paciente por ID")
    public ResponseEntity<PatientDTO> getPatientById(@PathVariable Long id) {
        log.info("GET /api/v1/patients/{}", id);
        return ResponseEntity.ok(patientService.getPatientById(id));
    }

    @GetMapping("/search")
    @Operation(summary = "Buscar pacientes por nombre")
    public ResponseEntity<List<PatientDTO>> searchPatients(@RequestParam String query) {
        log.info("GET /api/v1/patients/search?query={}", query);
        return ResponseEntity.ok(patientService.searchPatients(query));
    }
}
