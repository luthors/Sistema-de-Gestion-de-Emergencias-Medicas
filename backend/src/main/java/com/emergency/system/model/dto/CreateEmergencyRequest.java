package com.emergency.system.model.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para crear una nueva emergencia.
 * 
 * <p>
 * Contiene las validaciones necesarias para asegurar que
 * los datos recibidos del cliente sean correctos.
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
public class CreateEmergencyRequest {

    private Long patientId; // Opcional

    @NotBlank(message = "El nombre del llamante es requerido")
    @Size(max = 200, message = "El nombre no puede exceder 200 caracteres")
    private String callerName;

    @NotBlank(message = "El teléfono del llamante es requerido")
    @Pattern(regexp = "^[+]?[0-9\\s-()]{7,20}$", message = "Formato de teléfono inválido")
    private String callerPhone;

    @NotBlank(message = "El tipo de emergencia es requerido")
    @Size(max = 100, message = "El tipo no puede exceder 100 caracteres")
    private String emergencyType;

    @NotBlank(message = "La descripción es requerida")
    private String description;

    private String symptoms;

    @NotNull(message = "La latitud es requerida")
    @DecimalMin(value = "-90.0", message = "Latitud inválida")
    @DecimalMax(value = "90.0", message = "Latitud inválida")
    private Double latitude;

    @NotNull(message = "La longitud es requerida")
    @DecimalMin(value = "-180.0", message = "Longitud inválida")
    @DecimalMax(value = "180.0", message = "Longitud inválida")
    private Double longitude;

    @NotBlank(message = "La dirección es requerida")
    @Size(max = 500, message = "La dirección no puede exceder 500 caracteres")
    private String address;
}
