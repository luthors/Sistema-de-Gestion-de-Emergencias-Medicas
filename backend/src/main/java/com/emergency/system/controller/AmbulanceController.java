package com.emergency.system.controller;

import com.emergency.system.model.dto.AmbulanceDTO;
import com.emergency.system.model.entity.Ambulance;
import com.emergency.system.service.AmbulanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para gestión de Ambulancias.
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@RestController
@RequestMapping("/api/v1/ambulances")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Ambulances", description = "API para gestión de ambulancias")
public class AmbulanceController {

    private final AmbulanceService ambulanceService;

    @GetMapping("/available")
    @Operation(summary = "Listar ambulancias disponibles")
    public ResponseEntity<List<AmbulanceDTO>> getAvailableAmbulances() {
        log.info("GET /api/v1/ambulances/available");
        return ResponseEntity.ok(ambulanceService.getAvailableAmbulances());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener ambulancia por ID")
    public ResponseEntity<AmbulanceDTO> getAmbulanceById(@PathVariable Long id) {
        log.info("GET /api/v1/ambulances/{}", id);
        return ResponseEntity.ok(ambulanceService.getAmbulanceById(id));
    }

    @PatchMapping("/{id}/location")
    @Operation(summary = "Actualizar ubicación de ambulancia")
    public ResponseEntity<AmbulanceDTO> updateLocation(
            @PathVariable Long id,
            @Parameter(description = "Latitud") @RequestParam Double latitude,
            @Parameter(description = "Longitud") @RequestParam Double longitude) {

        log.info("PATCH /api/v1/ambulances/{}/location", id);
        return ResponseEntity.ok(ambulanceService.updateLocation(id, latitude, longitude));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Actualizar estado de ambulancia")
    public ResponseEntity<AmbulanceDTO> updateStatus(
            @PathVariable Long id,
            @RequestParam Ambulance.Status status) {

        log.info("PATCH /api/v1/ambulances/{}/status", id);
        return ResponseEntity.ok(ambulanceService.updateStatus(id, status));
    }
}
