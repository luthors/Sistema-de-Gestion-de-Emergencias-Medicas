package com.emergency.system.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Entidad que representa un Tipo de Ambulancia.
 * 
 * <p>
 * Define los diferentes tipos de ambulancias disponibles en el sistema,
 * cada una con capacidades y equipamiento específico.
 * </p>
 * 
 * <p>
 * <b>Tipos Comunes:</b>
 * </p>
 * <ul>
 * <li><b>BASIC</b>: Ambulancia básica de traslado</li>
 * <li><b>ADVANCED</b>: Ambulancia medicalizada con equipo avanzado</li>
 * <li><b>NEONATAL</b>: Especializada para neonatos</li>
 * <li><b>RESCUE</b>: Ambulancia de rescate con equipo especializado</li>
 * </ul>
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Entity
@Table(name = "ambulance_type")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AmbulanceType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nombre del tipo de ambulancia (único).
     * Ej: BASIC, ADVANCED, NEONATAL, RESCUE
     */
    @Column(name = "name", nullable = false, unique = true, length = 50)
    private String name;

    /**
     * Descripción del tipo de ambulancia y sus capacidades.
     */
    @Column(name = "description")
    private String description;

    /**
     * Fecha de creación del registro.
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
