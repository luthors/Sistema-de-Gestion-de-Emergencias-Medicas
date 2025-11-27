package com.emergency.system.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Entidad que representa un Rol en el sistema.
 * 
 * <p>
 * Los roles definen los permisos y accesos que tienen los usuarios
 * en el sistema. Implementa control de acceso basado en roles (RBAC).
 * </p>
 * 
 * <p>
 * <b>Roles del Sistema:</b>
 * </p>
 * <ul>
 * <li><b>ADMIN</b>: Administrador con acceso completo</li>
 * <li><b>OPERATOR</b>: Operador de emergencias (recibe llamadas)</li>
 * <li><b>DISPATCHER</b>: Despachador (asigna ambulancias)</li>
 * <li><b>PARAMEDIC</b>: Paramédico (atiende emergencias)</li>
 * <li><b>SUPERVISOR</b>: Supervisor (monitorea operaciones)</li>
 * </ul>
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Entity
@Table(name = "role")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {

    /**
     * Identificador único del rol.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nombre del rol (único).
     * Debe ser uno de: ADMIN, OPERATOR, DISPATCHER, PARAMEDIC, SUPERVISOR
     */
    @Column(name = "name", nullable = false, unique = true, length = 50)
    private String name;

    /**
     * Descripción del rol.
     */
    @Column(name = "description")
    private String description;

    /**
     * Fecha de creación del registro.
     * Se establece automáticamente al crear la entidad.
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Fecha de última actualización del registro.
     * Se actualiza automáticamente al modificar la entidad.
     */
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
