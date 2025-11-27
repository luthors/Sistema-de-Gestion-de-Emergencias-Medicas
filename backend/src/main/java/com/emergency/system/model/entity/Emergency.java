package com.emergency.system.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad que representa una Emergencia Médica.
 * 
 * <p>
 * Una emergencia es un incidente médico que requiere atención inmediata.
 * El sistema registra toda la información relevante y gestiona el flujo
 * desde la recepción de la llamada hasta la resolución del incidente.
 * </p>
 * 
 * <p>
 * <b>Flujo de Estados:</b>
 * </p>
 * 
 * <pre>
 * PENDING → ASSIGNED → IN_ROUTE → ON_SCENE → TRANSPORTING → ARRIVED_HOSPITAL → COMPLETED
 *    ↓
 * CANCELLED
 * </pre>
 * 
 * <p>
 * <b>Niveles de Prioridad:</b>
 * </p>
 * <ul>
 * <li><b>CRITICAL</b>: Riesgo de vida inmediato (paro cardíaco, trauma
 * severo)</li>
 * <li><b>HIGH</b>: Urgente pero estable (fracturas, hemorragias
 * controladas)</li>
 * <li><b>MEDIUM</b>: Requiere atención pero no es urgente</li>
 * <li><b>LOW</b>: No urgente, puede esperar</li>
 * </ul>
 * 
 * <p>
 * <b>Concurrencia:</b>
 * </p>
 * <p>
 * Utiliza <b>Optimistic Locking</b> para prevenir actualizaciones conflictivas.
 * Crítico cuando múltiples despachadores intentan asignar la misma emergencia.
 * </p>
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Entity
@Table(name = "emergency", indexes = {
        @Index(name = "idx_emergency_status", columnList = "status"),
        @Index(name = "idx_emergency_priority", columnList = "priority"),
        @Index(name = "idx_emergency_code", columnList = "code"),
        @Index(name = "idx_emergency_created_at", columnList = "created_at")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Emergency {

    /**
     * Estados posibles de una emergencia.
     */
    public enum Status {
        /** Pendiente de asignación de ambulancia */
        PENDING,
        /** Ambulancia asignada */
        ASSIGNED,
        /** Ambulancia en ruta al lugar del incidente */
        IN_ROUTE,
        /** Atendiendo en el lugar del incidente */
        ON_SCENE,
        /** Transportando paciente al hospital */
        TRANSPORTING,
        /** Llegó al hospital */
        ARRIVED_HOSPITAL,
        /** Emergencia completada */
        COMPLETED,
        /** Emergencia cancelada */
        CANCELLED
    }

    /**
     * Niveles de prioridad de una emergencia.
     */
    public enum Priority {
        /** Prioridad baja - No urgente */
        LOW,
        /** Prioridad media - Requiere atención */
        MEDIUM,
        /** Prioridad alta - Urgente */
        HIGH,
        /** Prioridad crítica - Riesgo de vida */
        CRITICAL
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Código único de la emergencia.
     * Formato: EMG-YYYYMMDD-NNN (ej: EMG-20241126-001)
     */
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    /**
     * Paciente asociado a la emergencia (opcional).
     * Puede ser null si el paciente no está identificado.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    private Patient patient;

    /**
     * Nombre de la persona que llama para reportar la emergencia.
     */
    @Column(name = "caller_name", nullable = false, length = 200)
    private String callerName;

    /**
     * Teléfono de contacto de quien llama.
     */
    @Column(name = "caller_phone", nullable = false, length = 20)
    private String callerPhone;

    /**
     * Tipo de emergencia (ej: "Paro Cardíaco", "Accidente de Tránsito").
     */
    @Column(name = "emergency_type", nullable = false, length = 100)
    private String emergencyType;

    /**
     * Descripción detallada de la emergencia.
     */
    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    /**
     * Síntomas reportados del paciente.
     */
    @Column(name = "symptoms", columnDefinition = "TEXT")
    private String symptoms;

    /**
     * Prioridad de la emergencia.
     * Puede ser calculada automáticamente basándose en los síntomas.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 20)
    private Priority priority;

    /**
     * Estado actual de la emergencia.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private Status status = Status.PENDING;

    /**
     * Latitud del lugar del incidente.
     * Utilizado para calcular la ambulancia más cercana.
     */
    @Column(name = "latitude", nullable = false, precision = 10, scale = 8)
    private BigDecimal latitude;

    /**
     * Longitud del lugar del incidente.
     */
    @Column(name = "longitude", nullable = false, precision = 11, scale = 8)
    private BigDecimal longitude;

    /**
     * Dirección completa del incidente.
     */
    @Column(name = "address", nullable = false, length = 500)
    private String address;

    /**
     * Operador que registró la emergencia.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    /**
     * Fecha y hora de creación de la emergencia.
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Fecha y hora de última actualización.
     */
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Versión para Optimistic Locking.
     * Previene que dos despachadores asignen la misma emergencia simultáneamente.
     */
    @Version
    @Column(name = "version")
    @Builder.Default
    private Long version = 0L;

    /**
     * Verifica si la emergencia está activa (no completada ni cancelada).
     * 
     * @return true si la emergencia está activa
     */
    public boolean isActive() {
        return status != Status.COMPLETED && status != Status.CANCELLED;
    }

    /**
     * Verifica si la emergencia es crítica.
     * 
     * @return true si la prioridad es CRITICAL
     */
    public boolean isCritical() {
        return priority == Priority.CRITICAL;
    }
}
