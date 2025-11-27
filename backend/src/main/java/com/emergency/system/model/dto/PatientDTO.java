package com.emergency.system.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO para respuesta de Patient.
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientDTO {

    private Long id;
    private String firstName;
    private String lastName;
    private String fullName;
    private String identificationNumber;
    private LocalDate dateOfBirth;
    private Integer age;
    private String gender;
    private String bloodType;
    private String allergies;
    private String medicalConditions;
    private String phone;
    private LocalDateTime createdAt;
}
