package com.emergency.system.controller;

import com.emergency.system.model.dto.CreateEmergencyRequest;
import com.emergency.system.model.dto.EmergencyDTO;
import com.emergency.system.model.entity.Emergency;
import com.emergency.system.service.EmergencyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para gestión de Emergencias.
 * 
 * <p>
 * Expone endpoints para crear, consultar y actualizar emergencias médicas.
 * </p>
 * 
 * <p>
 * <b>Base URL:</b> {@code /api/v1/emergencies}
 * </p>
 * 
 * <p>
 * <b>Documentación:</b> Disponible en Swagger UI: {@code /swagger-ui.html}
 * </p>
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@RestController
@RequestMapping("/api/v1/emergencies")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Emergencies", description = "API para gestión de emergencias médicas")
public class EmergencyController {

    private final EmergencyService emergencyService;

    /**
     * Crea una nueva emergencia.
     * 
     * @param request Datos de la emergencia a crear
     * @return EmergencyDTO con la emergencia creada
     */
    @PostMapping
    @Operation(summary = "Crear emergencia", description = "Crea una nueva emergencia médica. La prioridad se calcula automáticamente basándose en los síntomas.")
    public ResponseEntity<EmergencyDTO> createEmergency(
            @Valid @RequestBody CreateEmergencyRequest request,
            @Parameter(description = "ID del operador que crea la emergencia") @RequestHeader("X-User-Id") Long userId) {

        log.info("POST /api/v1/emergencies - Creating emergency for: {}", request.getCallerName());

        EmergencyDTO emergency = emergencyService.createEmergency(request, userId);

        return ResponseEntity.status(HttpStatus.CREATED).body(emergency);
    }

    /**
     * Obtiene una emergencia por su ID.
     * 
     * @param id ID de la emergencia
     * @return EmergencyDTO con los datos de la emergencia
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener emergencia por ID", description = "Retorna los detalles completos de una emergencia específica")
    public ResponseEntity<EmergencyDTO> getEmergencyById(
            @Parameter(description = "ID de la emergencia") @PathVariable Long id) {

        log.info("GET /api/v1/emergencies/{} - Getting emergency", id);

        EmergencyDTO emergency = emergencyService.getEmergencyById(id);

        return ResponseEntity.ok(emergency);
    }

    /**
     * Obtiene todas las emergencias activas.
     * 
     * @return Lista de emergencias activas
     */
    @GetMapping("/active")
    @Operation(summary = "Listar emergencias activas", description = "Retorna todas las emergencias que no están completadas ni canceladas, ordenadas por prioridad")
    public ResponseEntity<List<EmergencyDTO>> getActiveEmergencies() {

        log.info("GET /api/v1/emergencies/active - Getting active emergencies");

        List<EmergencyDTO> emergencies = emergencyService.getActiveEmergencies();

        return ResponseEntity.ok(emergencies);
    }

    /**
     * Obtiene emergencias críticas pendientes.
     * 
     * @return Lista de emergencias críticas pendientes
     */
    @GetMapping("/critical-pending")
    @Operation(summary = "Listar emergencias críticas pendientes", description = "Retorna emergencias con prioridad CRITICAL que están pendientes de asignación")
    public ResponseEntity<List<EmergencyDTO>> getCriticalPendingEmergencies() {

        log.info("GET /api/v1/emergencies/critical-pending - Getting critical pending emergencies");

        List<EmergencyDTO> emergencies = emergencyService.getCriticalPendingEmergencies();

        return ResponseEntity.ok(emergencies);
    }

    /**
     * Actualiza el estado de una emergencia.
     * 
     * @param id     ID de la emergencia
     * @param status Nuevo estado
     * @return EmergencyDTO con la emergencia actualizada
     */
    @PatchMapping("/{id}/status")
    @Operation(summary = "Actualizar estado de emergencia", description = "Cambia el estado de una emergencia (PENDING, ASSIGNED, IN_ROUTE, ON_SCENE, etc.)")
    public ResponseEntity<EmergencyDTO> updateStatus(
            @Parameter(description = "ID de la emergencia") @PathVariable Long id,
            @Parameter(description = "Nuevo estado") @RequestParam Emergency.Status status) {

        log.info("PATCH /api/v1/emergencies/{}/status - Updating to {}", id, status);

        EmergencyDTO emergency = emergencyService.updateStatus(id, status);

        return ResponseEntity.ok(emergency);
    }
}
