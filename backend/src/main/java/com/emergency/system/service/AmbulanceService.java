package com.emergency.system.service;

import com.emergency.system.model.dto.AmbulanceDTO;
import com.emergency.system.model.entity.Ambulance;
import com.emergency.system.repository.AmbulanceRepository;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para gestión de Ambulancias.
 * 
 * <p>
 * Implementa la lógica de negocio para gestionar ambulancias,
 * incluyendo tracking de ubicación y asignación con pessimistic locking.
 * </p>
 * 
 * <p>
 * <b>Concurrencia:</b>
 * </p>
 * <p>
 * Utiliza <b>Pessimistic Locking</b> al asignar ambulancias para prevenir
 * que dos despachadores asignen la misma ambulancia simultáneamente.
 * </p>
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AmbulanceService {

    private final AmbulanceRepository ambulanceRepository;

    /**
     * Obtiene todas las ambulancias disponibles para asignación.
     * 
     * @return Lista de ambulancias disponibles
     */
    @Transactional(readOnly = true)
    public List<AmbulanceDTO> getAvailableAmbulances() {
        return ambulanceRepository.findAvailableAmbulances()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene una ambulancia por su ID.
     * 
     * @param id ID de la ambulancia
     * @return DTO con la ambulancia
     * @throws RuntimeException si la ambulancia no existe
     */
    @Transactional(readOnly = true)
    public AmbulanceDTO getAmbulanceById(@NonNull Long id) {
        Ambulance ambulance = ambulanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ambulancia no encontrada: " + id));
        return mapToDTO(ambulance);
    }

    /**
     * Reserva una ambulancia para asignación con Pessimistic Lock.
     * 
     * <p>
     * <b>IMPORTANTE:</b> Este método usa Pessimistic Write Lock para
     * prevenir asignaciones dobles. El lock se mantiene hasta que la
     * transacción se complete.
     * </p>
     * 
     * <p>
     * <b>Uso típico:</b>
     * </p>
     * 
     * <pre>
     * // En DispatchService:
     * Ambulance ambulance = ambulanceService.reserveAmbulanceForAssignment(ambulanceId);
     * ambulance.setStatus(Ambulance.Status.ASSIGNED);
     * // ... crear dispatch ...
     * ambulanceRepository.save(ambulance);
     * // Commit de transacción libera el lock
     * </pre>
     * 
     * @param ambulanceId ID de la ambulancia
     * @return Ambulancia bloqueada para asignación
     * @throws RuntimeException si la ambulancia no está disponible
     */
    @Transactional
    public Ambulance reserveAmbulanceForAssignment(@NonNull Long ambulanceId) {
        log.info("Reserving ambulance {} with pessimistic lock", ambulanceId);

        return ambulanceRepository.findAvailableAmbulanceByIdWithLock(ambulanceId)
                .orElseThrow(() -> new RuntimeException(
                        "Ambulancia no disponible o ya asignada: " + ambulanceId));
    }

    /**
     * Actualiza la ubicación de una ambulancia.
     * 
     * <p>
     * Este método debe ser llamado periódicamente (cada 30 segundos)
     * desde la aplicación móvil del paramédico.
     * </p>
     * 
     * @param id        ID de la ambulancia
     * @param latitude  Nueva latitud
     * @param longitude Nueva longitud
     * @return DTO con la ambulancia actualizada
     * @throws RuntimeException si la ambulancia no existe
     */
    @Transactional
    public AmbulanceDTO updateLocation(@NonNull Long id, @NonNull Double latitude, @NonNull Double longitude) {
        log.debug("Updating location for ambulance {}: {}, {}", id, latitude, longitude);

        Ambulance ambulance = ambulanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ambulancia no encontrada: " + id));

        ambulance.setLatitude(BigDecimal.valueOf(latitude));
        ambulance.setLongitude(BigDecimal.valueOf(longitude));
        ambulance.setLastLocationUpdate(LocalDateTime.now());

        Ambulance updated = ambulanceRepository.save(ambulance);

        return mapToDTO(updated);
    }

    /**
     * Actualiza el estado de una ambulancia.
     * 
     * @param id        ID de la ambulancia
     * @param newStatus Nuevo estado
     * @return DTO con la ambulancia actualizada
     * @throws RuntimeException si la ambulancia no existe
     */
    @Transactional
    public AmbulanceDTO updateStatus(@NonNull Long id, @NonNull Ambulance.Status newStatus) {
        log.info("Updating ambulance {} status to {}", id, newStatus);

        Ambulance ambulance = ambulanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ambulancia no encontrada: " + id));

        ambulance.setStatus(newStatus);
        Ambulance updated = ambulanceRepository.save(ambulance);

        log.info("Ambulance {} status updated successfully", id);

        return mapToDTO(updated);
    }

    /**
     * Obtiene el conteo de ambulancias por estado.
     * 
     * @return Mapa con el conteo por estado
     */
    @Transactional(readOnly = true)
    public long countAvailableAmbulances() {
        return ambulanceRepository.countAvailableAmbulances();
    }

    /**
     * Convierte una entidad Ambulance a DTO.
     * 
     * @param ambulance Entidad a convertir
     * @return DTO con los datos de la ambulancia
     */
    private AmbulanceDTO mapToDTO(Ambulance ambulance) {
        return AmbulanceDTO.builder()
                .id(ambulance.getId())
                .code(ambulance.getCode())
                .licensePlate(ambulance.getLicensePlate())
                .typeName(ambulance.getType().getName())
                .status(ambulance.getStatus().name())
                .latitude(ambulance.getLatitude() != null ? ambulance.getLatitude().doubleValue() : null)
                .longitude(ambulance.getLongitude() != null ? ambulance.getLongitude().doubleValue() : null)
                .lastLocationUpdate(ambulance.getLastLocationUpdate())
                .isActive(ambulance.getIsActive())
                .createdAt(ambulance.getCreatedAt())
                .build();
    }
}
