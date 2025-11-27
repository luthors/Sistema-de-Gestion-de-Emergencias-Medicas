package com.emergency.system.repository;

import com.emergency.system.model.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad Patient.
 * 
 * <p>
 * Proporciona operaciones CRUD y consultas personalizadas para pacientes.
 * </p>
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    /**
     * Busca un paciente por su número de identificación.
     * 
     * @param identificationNumber Número de identificación
     * @return Optional con el paciente si existe
     */
    Optional<Patient> findByIdentificationNumber(String identificationNumber);

    /**
     * Busca pacientes por nombre (búsqueda parcial).
     * 
     * @param firstName Nombre del paciente
     * @return Lista de pacientes que coinciden
     */
    List<Patient> findByFirstNameContainingIgnoreCase(String firstName);

    /**
     * Busca pacientes por apellido (búsqueda parcial).
     * 
     * @param lastName Apellido del paciente
     * @return Lista de pacientes que coinciden
     */
    List<Patient> findByLastNameContainingIgnoreCase(String lastName);

    /**
     * Busca pacientes por nombre completo (búsqueda parcial en ambos campos).
     * 
     * @param searchTerm Término de búsqueda
     * @return Lista de pacientes que coinciden
     */
    @Query("SELECT p FROM Patient p WHERE LOWER(p.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(p.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Patient> searchByName(@Param("searchTerm") String searchTerm);

    /**
     * Busca pacientes por tipo de sangre.
     * 
     * @param bloodType Tipo de sangre
     * @return Lista de pacientes con ese tipo de sangre
     */
    List<Patient> findByBloodType(String bloodType);

    /**
     * Verifica si existe un paciente con el número de identificación especificado.
     * 
     * @param identificationNumber Número de identificación
     * @return true si existe
     */
    boolean existsByIdentificationNumber(String identificationNumber);
}
