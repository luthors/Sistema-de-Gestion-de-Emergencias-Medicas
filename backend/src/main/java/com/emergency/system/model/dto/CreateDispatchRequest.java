package com.emergency.system.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para crear un nuevo despacho (asignar ambulancia a emergencia).
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateDispatchRequest {

    @NotNull(message = "El ID de la emergencia es requerido")
    private Long emergencyId;

    @NotNull(message = "El ID de la ambulancia es requerido")
    private Long ambulanceId;

    private String notes;
}
