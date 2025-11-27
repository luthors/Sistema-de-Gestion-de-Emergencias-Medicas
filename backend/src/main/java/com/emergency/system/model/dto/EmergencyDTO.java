package com.emergency.system.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para respuesta de Emergency.
 * 
 * <p>
 * Este DTO se utiliza para enviar información de emergencias al cliente.
 * No incluye información sensible y puede tener una estructura diferente
 * a la entidad para optimizar la transferencia de datos.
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
public class EmergencyDTO {

    private Long id;
    private String code;
    private Long patientId;
    private String patientName;
    private String callerName;
    private String callerPhone;
    private String emergencyType;
    private String description;
    private String symptoms;
    private String priority;
    private String status;
    private Double latitude;
    private Double longitude;
    private String address;
    private Long createdById;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
