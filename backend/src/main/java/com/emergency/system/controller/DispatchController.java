package com.emergency.system.controller;

import com.emergency.system.model.dto.CreateDispatchRequest;
import com.emergency.system.model.dto.DispatchDTO;
import com.emergency.system.service.DispatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para gestión de Despachos.
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@RestController
@RequestMapping("/api/v1/dispatches")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Dispatches", description = "API para asignación de ambulancias a emergencias")
public class DispatchController {

    private final DispatchService dispatchService;

    @PostMapping
    @Operation(summary = "Crear despacho", description = "Asigna una ambulancia a una emergencia. Usa pessimistic locking para prevenir asignaciones dobles.")
    public ResponseEntity<DispatchDTO> createDispatch(
            @Valid @RequestBody CreateDispatchRequest request,
            @RequestHeader("X-User-Id") Long dispatcherId) {

        log.info("POST /api/v1/dispatches - Creating dispatch");
        DispatchDTO dispatch = dispatchService.createDispatch(request, dispatcherId);
        return ResponseEntity.status(HttpStatus.CREATED).body(dispatch);
    }

    @PostMapping("/{id}/arrival")
    @Operation(summary = "Registrar llegada", description = "Registra la llegada de la ambulancia al lugar del incidente")
    public ResponseEntity<DispatchDTO> recordArrival(@PathVariable Long id) {
        log.info("POST /api/v1/dispatches/{}/arrival", id);
        return ResponseEntity.ok(dispatchService.recordArrival(id));
    }

    @GetMapping("/emergency/{emergencyId}")
    @Operation(summary = "Obtener despachos por emergencia")
    public ResponseEntity<List<DispatchDTO>> getDispatchesByEmergency(@PathVariable Long emergencyId) {
        log.info("GET /api/v1/dispatches/emergency/{}", emergencyId);
        return ResponseEntity.ok(dispatchService.getDispatchesByEmergency(emergencyId));
    }

    @GetMapping("/metrics/average-response-time")
    @Operation(summary = "Obtener tiempo promedio de respuesta")
    public ResponseEntity<Double> getAverageResponseTime() {
        log.info("GET /api/v1/dispatches/metrics/average-response-time");
        return ResponseEntity.ok(dispatchService.getAverageResponseTime());
    }
}
