package com.emergency.system.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para respuesta de Ambulance.
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmbulanceDTO {

    private Long id;
    private String code;
    private String licensePlate;
    private String typeName;
    private String status;
    private Double latitude;
    private Double longitude;
    private LocalDateTime lastLocationUpdate;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
