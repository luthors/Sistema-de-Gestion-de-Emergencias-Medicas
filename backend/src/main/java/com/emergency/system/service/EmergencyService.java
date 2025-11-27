package com.emergency.system.service;

import com.emergency.system.model.dto.CreateEmergencyRequest;
import com.emergency.system.model.dto.EmergencyDTO;
import com.emergency.system.model.entity.Emergency;
import com.emergency.system.model.entity.Patient;
import com.emergency.system.model.entity.User;
import com.emergency.system.repository.EmergencyRepository;
import com.emergency.system.repository.PatientRepository;
import com.emergency.system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.List;
import lombok.NonNull;
import java.util.stream.Collectors;

/**
 * Servicio para gestión de Emergencias.
 * 
 * <p>
 * Implementa la lógica de negocio para crear, actualizar y consultar
 * emergencias.
 * Incluye cálculo automático de prioridad basado en síntomas y generación de
 * códigos únicos.
 * </p>
 * 
 * <p>
 * <b>Transacciones:</b>
 * </p>
 * <p>
 * Todos los métodos que modifican datos están anotados con
 * {@code @Transactional}
 * para garantizar consistencia y permitir rollback en caso de error.
 * </p>
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmergencyService {

    private final EmergencyRepository emergencyRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    /**
     * Crea una nueva emergencia.
     * 
     * <p>
     * <b>Proceso:</b>
     * </p>
     * <ol>
     * <li>Valida que el usuario (operador) exista</li>
     * <li>Si hay patientId, valida que el paciente exista</li>
     * <li>Genera código único para la emergencia</li>
     * <li>Calcula prioridad automáticamente basándose en síntomas</li>
     * <li>Guarda la emergencia en la BD</li>
     * <li>Retorna DTO con la emergencia creada</li>
     * </ol>
     * 
     * @param request Datos de la emergencia a crear
     * @param userId  ID del usuario (operador) que crea la emergencia
     * @return DTO con la emergencia creada
     * @throws RuntimeException si el usuario o paciente no existe
     */
    @Transactional
    public EmergencyDTO createEmergency(@NonNull CreateEmergencyRequest request, @NonNull Long userId) {
        log.info("Creating emergency for caller: {}", request.getCallerName());

        // Validar usuario
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado: " + userId));

        // Validar paciente si se proporciona
        Patient patient = null;
        if (request.getPatientId() != null) {
            patient = patientRepository.findById(Objects.requireNonNull(request.getPatientId()))
                    .orElseThrow(() -> new RuntimeException("Paciente no encontrado: " + request.getPatientId()));
        }

        // Generar código único
        String code = generateEmergencyCode();

        // Calcular prioridad automáticamente
        Emergency.Priority priority = calculatePriority(request.getSymptoms(), request.getDescription());

        // Crear entidad
        Emergency emergency = Emergency.builder()
                .code(code)
                .patient(patient)
                .callerName(request.getCallerName())
                .callerPhone(request.getCallerPhone())
                .emergencyType(request.getEmergencyType())
                .description(request.getDescription())
                .symptoms(request.getSymptoms())
                .priority(priority)
                .status(Emergency.Status.PENDING)
                .latitude(BigDecimal.valueOf(request.getLatitude()))
                .longitude(BigDecimal.valueOf(request.getLongitude()))
                .address(request.getAddress())
                .createdBy(user)
                .build();

        // Guardar
        Emergency saved = emergencyRepository.save(Objects.requireNonNull(emergency));

        log.info("Emergency created successfully: {}", saved.getCode());

        // Convertir a DTO y retornar
        return mapToDTO(saved);
    }

    /**
     * Obtiene una emergencia por su ID.
     * 
     * @param id ID de la emergencia
     * @return DTO con la emergencia
     * @throws RuntimeException si la emergencia no existe
     */
    @Transactional(readOnly = true)
    public EmergencyDTO getEmergencyById(@NonNull Long id) {
        Emergency emergency = emergencyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Emergencia no encontrada: " + id));
        return mapToDTO(emergency);
    }

    /**
     * Obtiene todas las emergencias activas.
     * 
     * @return Lista de DTOs con emergencias activas
     */
    @Transactional(readOnly = true)
    public List<EmergencyDTO> getActiveEmergencies() {
        return emergencyRepository.findActiveEmergencies()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene emergencias críticas pendientes de asignación.
     * 
     * @return Lista de DTOs con emergencias críticas pendientes
     */
    @Transactional(readOnly = true)
    public List<EmergencyDTO> getCriticalPendingEmergencies() {
        return emergencyRepository.findCriticalPendingEmergencies()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Actualiza el estado de una emergencia.
     * 
     * <p>
     * <b>Concurrencia:</b> Utiliza Optimistic Locking.
     * Si la emergencia fue modificada por otro usuario, lanzará
     * OptimisticLockException.
     * </p>
     * 
     * @param id        ID de la emergencia
     * @param newStatus Nuevo estado
     * @return DTO con la emergencia actualizada
     * @throws RuntimeException si la emergencia no existe
     */
    @Transactional
    public EmergencyDTO updateStatus(@NonNull Long id, @NonNull Emergency.Status newStatus) {
        log.info("Updating emergency {} status to {}", id, newStatus);

        Emergency emergency = emergencyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Emergencia no encontrada: " + id));

        emergency.setStatus(newStatus);
        Emergency updated = emergencyRepository.save(Objects.requireNonNull(emergency));

        log.info("Emergency {} status updated successfully", id);

        return mapToDTO(updated);
    }

    /**
     * Genera un código único para la emergencia.
     * Formato: EMG-YYYYMMDD-NNN
     * 
     * @return Código único
     */
    private String generateEmergencyCode() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "EMG-" + dateStr + "-";

        // Buscar el último código del día
        int counter = 1;
        String code;
        do {
            code = prefix + String.format("%03d", counter);
            counter++;
        } while (emergencyRepository.existsByCode(code));

        return code;
    }

    /**
     * Calcula la prioridad de la emergencia basándose en síntomas.
     * 
     * <p>
     * <b>Palabras clave para CRITICAL:</b>
     * </p>
     * <ul>
     * <li>paro cardíaco, infarto, ACV, derrame</li>
     * <li>inconsciente, no responde</li>
     * <li>hemorragia severa, sangrado abundante</li>
     * <li>dificultad respiratoria severa, no puede respirar</li>
     * </ul>
     * 
     * @param symptoms    Síntomas reportados
     * @param description Descripción de la emergencia
     * @return Prioridad calculada
     */
    private Emergency.Priority calculatePriority(String symptoms, String description) {
        String combined = (symptoms + " " + description).toLowerCase();

        // Palabras clave críticas
        String[] criticalKeywords = {
                "paro cardíaco", "paro cardiaco", "infarto", "acv", "derrame",
                "inconsciente", "no responde", "hemorragia severa", "sangrado abundante",
                "no puede respirar", "asfixia", "ahogamiento"
        };

        for (String keyword : criticalKeywords) {
            if (combined.contains(keyword)) {
                return Emergency.Priority.CRITICAL;
            }
        }

        // Palabras clave alta prioridad
        String[] highKeywords = {
                "fractura", "accidente", "caída", "golpe fuerte", "dolor intenso",
                "hemorragia", "sangrado", "quemadura"
        };

        for (String keyword : highKeywords) {
            if (combined.contains(keyword)) {
                return Emergency.Priority.HIGH;
            }
        }

        // Por defecto, prioridad media
        return Emergency.Priority.MEDIUM;
    }

    /**
     * Convierte una entidad Emergency a DTO.
     * 
     * @param emergency Entidad a convertir
     * @return DTO con los datos de la emergencia
     */
    private EmergencyDTO mapToDTO(Emergency emergency) {
        return EmergencyDTO.builder()
                .id(emergency.getId())
                .code(emergency.getCode())
                .patientId(emergency.getPatient() != null ? emergency.getPatient().getId() : null)
                .patientName(emergency.getPatient() != null ? emergency.getPatient().getFullName() : null)
                .callerName(emergency.getCallerName())
                .callerPhone(emergency.getCallerPhone())
                .emergencyType(emergency.getEmergencyType())
                .description(emergency.getDescription())
                .symptoms(emergency.getSymptoms())
                .priority(emergency.getPriority().name())
                .status(emergency.getStatus().name())
                .latitude(emergency.getLatitude() != null ? emergency.getLatitude().doubleValue() : null)
                .longitude(emergency.getLongitude() != null ? emergency.getLongitude().doubleValue() : null)
                .address(emergency.getAddress())
                .createdById(emergency.getCreatedBy().getId())
                .createdByName(emergency.getCreatedBy().getFullName())
                .createdAt(emergency.getCreatedAt())
                .updatedAt(emergency.getUpdatedAt())
                .build();
    }
}
