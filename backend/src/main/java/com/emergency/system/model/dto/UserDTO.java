package com.emergency.system.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para respuesta de User.
 * 
 * <p>
 * <b>IMPORTANTE:</b> Este DTO NO incluye el campo passwordHash
 * por razones de seguridad. Nunca se debe exponer el hash de contraseña.
 * </p>
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private String roleName;
    private Boolean isActive;
    private LocalDateTime lastLogin;
    private LocalDateTime createdAt;

    /**
     * Obtiene el nombre completo del usuario.
     * 
     * @return Nombre completo
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
}
