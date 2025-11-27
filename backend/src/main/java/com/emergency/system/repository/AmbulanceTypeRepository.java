package com.emergency.system.repository;

import com.emergency.system.model.entity.AmbulanceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio para la entidad AmbulanceType.
 * 
 * <p>
 * Proporciona operaciones CRUD y consultas personalizadas para tipos de
 * ambulancias.
 * </p>
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Repository
public interface AmbulanceTypeRepository extends JpaRepository<AmbulanceType, Long> {

    /**
     * Busca un tipo de ambulancia por su nombre.
     * 
     * @param name Nombre del tipo (ej: "BASIC", "ADVANCED")
     * @return Optional con el tipo si existe
     */
    Optional<AmbulanceType> findByName(String name);

    /**
     * Verifica si existe un tipo con el nombre especificado.
     * 
     * @param name Nombre del tipo
     * @return true si existe
     */
    boolean existsByName(String name);
}
