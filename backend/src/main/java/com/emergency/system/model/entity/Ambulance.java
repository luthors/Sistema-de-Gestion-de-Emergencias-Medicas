package com.emergency.system.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad que representa una Ambulancia.
 * 
 * <p>
 * Gestiona la información de las ambulancias disponibles en el sistema,
 * incluyendo su ubicación en tiempo real, estado actual, y tipo.
 * </p>
 * 
 * <p>
 * <b>Estados de Ambulancia:</b>
 * </p>
 * <ul>
 * <li><b>AVAILABLE</b>: Disponible para asignación</li>
 * <li><b>ASSIGNED</b>: Asignada a una emergencia</li>
 * <li><b>EN_ROUTE</b>: En ruta al lugar del incidente</li>
 * <li><b>ON_SCENE</b>: Atendiendo en el lugar</li>
 * <li><b>TRANSPORTING</b>: Transportando paciente</li>
 * <li><b>RETURNING</b>: Regresando a base</li>
 * <li><b>MAINTENANCE</b>: En mantenimiento programado</li>
 * <li><b>OUT_OF_SERVICE</b>: Fuera de servicio</li>
 * </ul>
 * 
 * <p>
 * <b>Concurrencia:</b>
 * </p>
 * <p>
 * Utiliza <b>Optimistic Locking</b> para prevenir asignaciones dobles.
 * Crítico cuando múltiples despachadores intentan asignar la misma ambulancia.
 * </p>
 * 
 * <p>
 * <b>Geolocalización:</b>
 * </p>
 * <p>
 * La ubicación se actualiza periódicamente (cada 30 segundos) para
 * calcular la ambulancia más cercana a una emergencia.
 * </p>
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Entity
@Table(name = "ambulance", indexes = {
        @Index(name = "idx_ambulance_status", columnList = "status"),
        @Index(name = "idx_ambulance_code", columnList = "code")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ambulance {

    /**
     * Estados posibles de una ambulancia.
     */
    public enum Status {
        /** Disponible para asignación */
        AVAILABLE,
        /** Asignada a una emergencia */
        ASSIGNED,
        /** En ruta al lugar del incidente */
        EN_ROUTE,
        /** Atendiendo en el lugar del incidente */
        ON_SCENE,
        /** Transportando paciente al hospital */
        TRANSPORTING,
        /** Regresando a la base */
        RETURNING,
        /** En mantenimiento programado */
        MAINTENANCE,
        /** Fuera de servicio */
        OUT_OF_SERVICE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Código único de la ambulancia.
     * Formato: AMB-XXX (ej: AMB-001, AMB-002)
     */
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    /**
     * Placa del vehículo (única).
     */
    @Column(name = "license_plate", nullable = false, unique = true, length = 20)
    private String licensePlate;

    /**
     * Tipo de ambulancia (básica, avanzada, neonatal, etc.).
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "type_id", nullable = false)
    private AmbulanceType type;

    /**
     * Estado actual de la ambulancia.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private Status status = Status.AVAILABLE;

    /**
     * Latitud de la ubicación actual de la ambulancia.
     * Se actualiza periódicamente para cálculos de proximidad.
     */
    @Column(name = "latitude", precision = 10, scale = 8)
    private BigDecimal latitude;

    /**
     * Longitud de la ubicación actual de la ambulancia.
     */
    @Column(name = "longitude", precision = 11, scale = 8)
    private BigDecimal longitude;

    /**
     * Fecha y hora de la última actualización de ubicación.
     * Utilizado para detectar ambulancias con ubicación desactualizada.
     */
    @Column(name = "last_location_update")
    private LocalDateTime lastLocationUpdate;

    /**
     * Indica si la ambulancia está activa en el sistema.
     * Ambulancias inactivas no se pueden asignar.
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /**
     * Fecha de creación del registro.
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Fecha de última actualización del registro.
     */
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Versión para Optimistic Locking.
     * Previene que dos despachadores asignen la misma ambulancia simultáneamente.
     */
    @Version
    @Column(name = "version")
    @Builder.Default
    private Long version = 0L;

    /**
     * Verifica si la ambulancia está disponible para asignación.
     * 
     * @return true si está activa y en estado AVAILABLE
     */
    public boolean isAvailableForAssignment() {
        return isActive && status == Status.AVAILABLE;
    }

    /**
     * Verifica si la ambulancia está en servicio activo.
     * 
     * @return true si está en cualquier estado de servicio activo
     */
    public boolean isInService() {
        return status != Status.MAINTENANCE &&
                status != Status.OUT_OF_SERVICE;
    }

    /**
     * Verifica si la ubicación está actualizada (menos de 5 minutos).
     * 
     * @return true si la ubicación es reciente
     */
    public boolean hasRecentLocation() {
        if (lastLocationUpdate == null) {
            return false;
        }
        return lastLocationUpdate.isAfter(LocalDateTime.now().minusMinutes(5));
    }
}
