package com.emergency.system.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Entidad que representa un Despacho de Ambulancia.
 * 
 * <p>
 * Registra la asignación de una ambulancia a una emergencia específica,
 * incluyendo tiempos de respuesta y notas del despacho.
 * </p>
 * 
 * <p>
 * <b>Métricas de Desempeño:</b>
 * </p>
 * <p>
 * Esta entidad es crítica para medir los tiempos de respuesta del sistema:
 * <ul>
 * <li>Tiempo de asignación (assignedAt)</li>
 * <li>Tiempo estimado de llegada (estimatedArrivalTime)</li>
 * <li>Tiempo real de llegada (actualArrivalTime)</li>
 * <li>Tiempo de respuesta total (responseTimeSeconds)</li>
 * </ul>
 * 
 * <p>
 * <b>Relaciones:</b>
 * </p>
 * <ul>
 * <li>Una emergencia puede tener múltiples despachos (reasignaciones)</li>
 * <li>Una ambulancia puede tener múltiples despachos históricos</li>
 * <li>Un despachador (usuario) puede realizar múltiples despachos</li>
 * </ul>
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Entity
@Table(name = "dispatch", indexes = {
        @Index(name = "idx_dispatch_emergency", columnList = "emergency_id"),
        @Index(name = "idx_dispatch_ambulance", columnList = "ambulance_id"),
        @Index(name = "idx_dispatch_assigned_at", columnList = "assigned_at")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Dispatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Emergencia a la que se asigna la ambulancia.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "emergency_id", nullable = false)
    private Emergency emergency;

    /**
     * Ambulancia asignada a la emergencia.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ambulance_id", nullable = false)
    private Ambulance ambulance;

    /**
     * Usuario (despachador) que realizó la asignación.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by", nullable = false)
    private User assignedBy;

    /**
     * Fecha y hora en que se realizó la asignación.
     */
    @Column(name = "assigned_at", nullable = false)
    @Builder.Default
    private LocalDateTime assignedAt = LocalDateTime.now();

    /**
     * Tiempo estimado de llegada al lugar del incidente.
     * Calculado basándose en la distancia y condiciones de tráfico.
     */
    @Column(name = "estimated_arrival_time")
    private LocalDateTime estimatedArrivalTime;

    /**
     * Tiempo real de llegada al lugar del incidente.
     * Se registra cuando la ambulancia cambia a estado ON_SCENE.
     */
    @Column(name = "actual_arrival_time")
    private LocalDateTime actualArrivalTime;

    /**
     * Tiempo de respuesta en segundos.
     * Calculado como la diferencia entre assignedAt y actualArrivalTime.
     */
    @Column(name = "response_time_seconds")
    private Integer responseTimeSeconds;

    /**
     * Notas adicionales del despacho.
     * Puede incluir instrucciones especiales o información relevante.
     */
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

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
     * Calcula y establece el tiempo de respuesta en segundos.
     * Debe llamarse cuando se registra el tiempo real de llegada.
     */
    public void calculateResponseTime() {
        if (assignedAt != null && actualArrivalTime != null) {
            long seconds = java.time.Duration.between(assignedAt, actualArrivalTime).getSeconds();
            this.responseTimeSeconds = (int) seconds;
        }
    }

    /**
     * Verifica si la ambulancia llegó dentro del tiempo estimado.
     * 
     * @return true si llegó antes o en el tiempo estimado, false si se retrasó
     */
    public boolean arrivedOnTime() {
        if (estimatedArrivalTime == null || actualArrivalTime == null) {
            return false;
        }
        return actualArrivalTime.isBefore(estimatedArrivalTime) ||
                actualArrivalTime.isEqual(estimatedArrivalTime);
    }

    /**
     * Verifica si el despacho está completado (ambulancia llegó).
     * 
     * @return true si hay tiempo real de llegada registrado
     */
    public boolean isCompleted() {
        return actualArrivalTime != null;
    }
}
