package com.emergency.system.repository;

import com.emergency.system.model.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio para la entidad Role.
 * 
 * <p>
 * Proporciona operaciones CRUD y consultas personalizadas para roles del
 * sistema.
 * </p>
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    /**
     * Busca un rol por su nombre.
     * 
     * @param name Nombre del rol (ej: "ADMIN", "OPERATOR")
     * @return Optional con el rol si existe
     */
    Optional<Role> findByName(String name);

    /**
     * Verifica si existe un rol con el nombre especificado.
     * 
     * @param name Nombre del rol
     * @return true si el rol existe
     */
    boolean existsByName(String name);
}
