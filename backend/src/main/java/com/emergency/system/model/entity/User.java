package com.emergency.system.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Entidad que representa un Usuario del sistema.
 * 
 * <p>
 * Los usuarios pueden tener diferentes roles que determinan sus permisos
 * y funcionalidades disponibles en el sistema.
 * </p>
 * 
 * <p>
 * <b>Características de Seguridad:</b>
 * </p>
 * <ul>
 * <li>Contraseña hasheada con BCrypt</li>
 * <li>Control de intentos fallidos de login</li>
 * <li>Bloqueo temporal después de múltiples intentos fallidos</li>
 * <li>Optimistic locking para prevenir actualizaciones concurrentes</li>
 * </ul>
 * 
 * <p>
 * <b>Concurrencia:</b>
 * </p>
 * <p>
 * Utiliza <b>Optimistic Locking</b> mediante el campo {@code version}.
 * Si dos transacciones intentan actualizar el mismo usuario simultáneamente,
 * una fallará con {@code OptimisticLockException}.
 * </p>
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 * 
 * @see Role
 * @see jakarta.persistence.Version
 */
@Entity
@Table(name = "user", indexes = {
        @Index(name = "idx_user_email", columnList = "email"),
        @Index(name = "idx_user_username", columnList = "username"),
        @Index(name = "idx_user_role", columnList = "role_id")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    /**
     * Identificador único del usuario.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nombre de usuario único.
     * Utilizado para el inicio de sesión.
     */
    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    /**
     * Email único del usuario.
     * También puede utilizarse para el inicio de sesión.
     */
    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    /**
     * Contraseña hasheada con BCrypt.
     * <b>NUNCA</b> se debe almacenar la contraseña en texto plano.
     */
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    /**
     * Nombre del usuario.
     */
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    /**
     * Apellido del usuario.
     */
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    /**
     * Teléfono de contacto del usuario.
     */
    @Column(name = "phone", length = 20)
    private String phone;

    /**
     * Rol del usuario.
     * Define los permisos y accesos del usuario en el sistema.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    /**
     * Indica si el usuario está activo.
     * Los usuarios inactivos no pueden iniciar sesión.
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /**
     * Fecha y hora del último inicio de sesión exitoso.
     */
    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    /**
     * Número de intentos fallidos de inicio de sesión consecutivos.
     * Se resetea a 0 después de un login exitoso.
     */
    @Column(name = "failed_login_attempts", nullable = false)
    @Builder.Default
    private Integer failedLoginAttempts = 0;

    /**
     * Fecha y hora hasta la cual el usuario está bloqueado.
     * Después de múltiples intentos fallidos, el usuario se bloquea temporalmente.
     */
    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    /**
     * Fecha de creación del usuario.
     * Se establece automáticamente al crear la entidad.
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Fecha de última actualización del usuario.
     * Se actualiza automáticamente al modificar la entidad.
     */
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Versión para Optimistic Locking.
     * 
     * <p>
     * Este campo se incrementa automáticamente en cada actualización.
     * Si dos transacciones intentan actualizar el mismo registro simultáneamente,
     * la segunda fallará con {@code OptimisticLockException}.
     * </p>
     * 
     * <p>
     * <b>Ejemplo de uso:</b>
     * </p>
     * 
     * <pre>
     * try {
     *     user.setEmail("nuevo@email.com");
     *     userRepository.save(user);
     * } catch (OptimisticLockException e) {
     *     // Otro usuario modificó este registro
     *     // Recargar y reintentar
     * }
     * </pre>
     */
    @Version
    @Column(name = "version")
    @Builder.Default
    private Long version = 0L;

    /**
     * Verifica si el usuario está bloqueado actualmente.
     * 
     * @return true si el usuario está bloqueado, false en caso contrario
     */
    public boolean isLocked() {
        return lockedUntil != null && lockedUntil.isAfter(LocalDateTime.now());
    }

    /**
     * Obtiene el nombre completo del usuario.
     * 
     * @return Nombre completo en formato "Nombre Apellido"
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
}
