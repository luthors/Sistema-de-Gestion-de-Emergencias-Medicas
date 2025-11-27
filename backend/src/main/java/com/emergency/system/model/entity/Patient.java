package com.emergency.system.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidad que representa un Paciente.
 * 
 * <p>
 * Almacena información médica y personal del paciente para facilitar
 * la atención en emergencias. Esta información puede ser crítica para
 * los paramédicos (alergias, condiciones médicas, tipo de sangre).
 * </p>
 * 
 * <p>
 * <b>Privacidad:</b>
 * </p>
 * <p>
 * Esta entidad contiene información sensible protegida por leyes de
 * privacidad médica. El acceso debe estar controlado y auditado.
 * </p>
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Entity
@Table(name = "patient", indexes = {
        @Index(name = "idx_patient_identification", columnList = "identification_number")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Patient {

    /**
     * Género del paciente.
     */
    public enum Gender {
        /** Masculino */
        MALE,
        /** Femenino */
        FEMALE,
        /** Otro */
        OTHER
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nombre del paciente.
     */
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    /**
     * Apellido del paciente.
     */
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    /**
     * Número de identificación (cédula, pasaporte, etc.).
     */
    @Column(name = "identification_number", length = 50)
    private String identificationNumber;

    /**
     * Fecha de nacimiento del paciente.
     */
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    /**
     * Género del paciente.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "gender", length = 10)
    private Gender gender;

    /**
     * Tipo de sangre (A+, O-, AB+, etc.).
     * Información crítica para transfusiones de emergencia.
     */
    @Column(name = "blood_type", length = 5)
    private String bloodType;

    /**
     * Alergias conocidas del paciente.
     * Información crítica para evitar reacciones adversas a medicamentos.
     */
    @Column(name = "allergies", columnDefinition = "TEXT")
    private String allergies;

    /**
     * Condiciones médicas preexistentes.
     * Ej: diabetes, hipertensión, asma, epilepsia, etc.
     */
    @Column(name = "medical_conditions", columnDefinition = "TEXT")
    private String medicalConditions;

    /**
     * Teléfono de contacto del paciente.
     */
    @Column(name = "phone", length = 20)
    private String phone;

    /**
     * Fecha de creación del registro.
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Fecha de última actualización del registro.
     */
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Obtiene el nombre completo del paciente.
     * 
     * @return Nombre completo en formato "Nombre Apellido"
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Calcula la edad del paciente.
     * 
     * @return Edad en años, o null si no hay fecha de nacimiento
     */
    public Integer getAge() {
        if (dateOfBirth == null) {
            return null;
        }
        return LocalDate.now().getYear() - dateOfBirth.getYear();
    }

    /**
     * Verifica si el paciente tiene alergias registradas.
     * 
     * @return true si tiene alergias
     */
    public boolean hasAllergies() {
        return allergies != null && !allergies.trim().isEmpty();
    }

    /**
     * Verifica si el paciente tiene condiciones médicas registradas.
     * 
     * @return true si tiene condiciones médicas
     */
    public boolean hasMedicalConditions() {
        return medicalConditions != null && !medicalConditions.trim().isEmpty();
    }
}
