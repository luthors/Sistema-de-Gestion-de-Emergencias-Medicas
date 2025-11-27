package com.emergency.system.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para respuesta de Dispatch.
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DispatchDTO {

    private Long id;
    private Long emergencyId;
    private String emergencyCode;
    private Long ambulanceId;
    private String ambulanceCode;
    private Long assignedById;
    private String assignedByName;
    private LocalDateTime assignedAt;
    private LocalDateTime estimatedArrivalTime;
    private LocalDateTime actualArrivalTime;
    private Integer responseTimeSeconds;
    private String notes;
    private Boolean isCompleted;
    private Boolean arrivedOnTime;
}
