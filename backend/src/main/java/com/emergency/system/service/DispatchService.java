package com.emergency.system.service;

import com.emergency.system.model.dto.CreateDispatchRequest;
import com.emergency.system.model.dto.DispatchDTO;
import com.emergency.system.model.entity.Ambulance;
import com.emergency.system.model.entity.Dispatch;
import com.emergency.system.model.entity.Emergency;
import com.emergency.system.model.entity.User;
import com.emergency.system.repository.DispatchRepository;
import com.emergency.system.repository.EmergencyRepository;
import com.emergency.system.repository.UserRepository;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para gestión de Despachos.
 * 
 * <p>
 * Implementa la lógica de negocio para asignar ambulancias a emergencias,
 * calcular tiempos de respuesta y generar métricas de desempeño.
 * </p>
 * 
 * <p>
 * <b>Concurrencia:</b>
 * </p>
 * <p>
 * Utiliza Pessimistic Locking (a través de AmbulanceService) para
 * prevenir asignaciones dobles de ambulancias.
 * </p>
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DispatchService {

    private final DispatchRepository dispatchRepository;
    private final EmergencyRepository emergencyRepository;
    private final UserRepository userRepository;
    private final AmbulanceService ambulanceService;

    /**
     * Crea un nuevo despacho (asigna ambulancia a emergencia).
     * 
     * <p>
     * <b>Proceso con Pessimistic Locking:</b>
     * </p>
     * <ol>
     * <li>Valida que la emergencia exista y esté PENDING</li>
     * <li>Reserva la ambulancia con PESSIMISTIC_WRITE lock</li>
     * <li>Actualiza estado de emergencia a ASSIGNED</li>
     * <li>Actualiza estado de ambulancia a ASSIGNED</li>
     * <li>Calcula ETA (tiempo estimado de llegada)</li>
     * <li>Crea el registro de despacho</li>
     * <li>Commit libera el lock</li>
     * </ol>
     * 
     * <p>
     * Si otro despachador intenta asignar la misma ambulancia simultáneamente,
     * uno esperará el lock y luego fallará porque la ambulancia ya no estará
     * disponible.
     * </p>
     * 
     * @param request      Datos del despacho
     * @param dispatcherId ID del usuario (despachador)
     * @return DTO con el despacho creado
     * @throws RuntimeException si la emergencia o ambulancia no están disponibles
     */
    @Transactional
    public DispatchDTO createDispatch(@NonNull CreateDispatchRequest request, @NonNull Long dispatcherId) {
        log.info("Creating dispatch: Emergency {} -> Ambulance {}",
                request.getEmergencyId(), request.getAmbulanceId());

        // Validar usuario
        User dispatcher = userRepository.findById(dispatcherId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado: " + dispatcherId));

        // Validar emergencia
        Emergency emergency = emergencyRepository.findById(Objects.requireNonNull(request.getEmergencyId()))
                .orElseThrow(() -> new RuntimeException("Emergencia no encontrada: " + request.getEmergencyId()));

        if (emergency.getStatus() != Emergency.Status.PENDING) {
            throw new RuntimeException("La emergencia ya fue asignada o no está pendiente");
        }

        // Reservar ambulancia con PESSIMISTIC LOCK
        Ambulance ambulance = ambulanceService
                .reserveAmbulanceForAssignment(Objects.requireNonNull(request.getAmbulanceId()));

        // Calcular ETA (simplificado - en producción usaría API de mapas)
        LocalDateTime eta = calculateETA(ambulance, emergency);

        // Actualizar estados
        emergency.setStatus(Emergency.Status.ASSIGNED);
        ambulance.setStatus(Ambulance.Status.ASSIGNED);

        // Crear despacho
        Dispatch dispatch = Dispatch.builder()
                .emergency(emergency)
                .ambulance(ambulance)
                .assignedBy(dispatcher)
                .assignedAt(LocalDateTime.now())
                .estimatedArrivalTime(eta)
                .notes(request.getNotes())
                .build();

        Dispatch saved = dispatchRepository.save(Objects.requireNonNull(dispatch));

        log.info("Dispatch created successfully: Emergency {} assigned to Ambulance {}",
                emergency.getCode(), ambulance.getCode());

        return mapToDTO(saved);
    }

    /**
     * Registra la llegada de la ambulancia al lugar del incidente.
     * 
     * @param dispatchId ID del despacho
     * @return DTO con el despacho actualizado
     * @throws RuntimeException si el despacho no existe
     */
    @Transactional
    public DispatchDTO recordArrival(@NonNull Long dispatchId) {
        log.info("Recording arrival for dispatch {}", dispatchId);

        Dispatch dispatch = dispatchRepository.findById(dispatchId)
                .orElseThrow(() -> new RuntimeException("Despacho no encontrado: " + dispatchId));

        dispatch.setActualArrivalTime(LocalDateTime.now());
        dispatch.calculateResponseTime();

        // Actualizar estado de emergencia
        dispatch.getEmergency().setStatus(Emergency.Status.ON_SCENE);
        dispatch.getAmbulance().setStatus(Ambulance.Status.ON_SCENE);

        Dispatch updated = dispatchRepository.save(dispatch);

        log.info("Arrival recorded for dispatch {}. Response time: {} seconds",
                dispatchId, updated.getResponseTimeSeconds());

        return mapToDTO(updated);
    }

    /**
     * Obtiene todos los despachos de una emergencia.
     * 
     * @param emergencyId ID de la emergencia
     * @return Lista de despachos
     */
    @Transactional(readOnly = true)
    public List<DispatchDTO> getDispatchesByEmergency(@NonNull Long emergencyId) {
        return dispatchRepository.findByEmergencyId(emergencyId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Calcula el tiempo promedio de respuesta.
     * 
     * @return Tiempo promedio en segundos
     */
    @Transactional(readOnly = true)
    public Double getAverageResponseTime() {
        return dispatchRepository.calculateAverageResponseTime();
    }

    /**
     * Calcula el ETA (Estimated Time of Arrival).
     * 
     * <p>
     * <b>Simplificado:</b> En producción, esto usaría una API de mapas
     * (Google Maps, Mapbox) para calcular el tiempo real considerando tráfico.
     * </p>
     * 
     * @param ambulance Ambulancia asignada
     * @param emergency Emergencia
     * @return Tiempo estimado de llegada
     */
    private LocalDateTime calculateETA(Ambulance ambulance, Emergency emergency) {
        // Cálculo simplificado: 5 minutos por defecto
        // En producción: calcular distancia real y considerar tráfico
        int estimatedMinutes = 5;

        if (emergency.getPriority() == Emergency.Priority.CRITICAL) {
            estimatedMinutes = 3; // Prioridad a emergencias críticas
        }

        return LocalDateTime.now().plusMinutes(estimatedMinutes);
    }

    /**
     * Convierte una entidad Dispatch a DTO.
     * 
     * @param dispatch Entidad a convertir
     * @return DTO con los datos del despacho
     */
    private DispatchDTO mapToDTO(Dispatch dispatch) {
        return DispatchDTO.builder()
                .id(dispatch.getId())
                .emergencyId(dispatch.getEmergency().getId())
                .emergencyCode(dispatch.getEmergency().getCode())
                .ambulanceId(dispatch.getAmbulance().getId())
                .ambulanceCode(dispatch.getAmbulance().getCode())
                .assignedById(dispatch.getAssignedBy().getId())
                .assignedByName(dispatch.getAssignedBy().getFullName())
                .assignedAt(dispatch.getAssignedAt())
                .estimatedArrivalTime(dispatch.getEstimatedArrivalTime())
                .actualArrivalTime(dispatch.getActualArrivalTime())
                .responseTimeSeconds(dispatch.getResponseTimeSeconds())
                .notes(dispatch.getNotes())
                .isCompleted(dispatch.isCompleted())
                .arrivedOnTime(dispatch.getActualArrivalTime() != null ? dispatch.arrivedOnTime() : null)
                .build();
    }
}
