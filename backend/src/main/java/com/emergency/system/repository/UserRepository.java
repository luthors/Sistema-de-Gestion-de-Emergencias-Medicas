package com.emergency.system.repository;

import com.emergency.system.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad User.
 * 
 * <p>
 * Proporciona operaciones CRUD y consultas personalizadas para usuarios del
 * sistema.
 * </p>
 * 
 * <p>
 * <b>Consultas Importantes:</b>
 * </p>
 * <ul>
 * <li>Búsqueda por username o email (para login)</li>
 * <li>Búsqueda por rol</li>
 * <li>Filtrado por estado activo</li>
 * </ul>
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Busca un usuario por su username.
     * 
     * @param username Username del usuario
     * @return Optional con el usuario si existe
     */
    Optional<User> findByUsername(String username);

    /**
     * Busca un usuario por su email.
     * 
     * @param email Email del usuario
     * @return Optional con el usuario si existe
     */
    Optional<User> findByEmail(String email);

    /**
     * Busca un usuario por username o email.
     * Útil para permitir login con cualquiera de los dos.
     * 
     * @param username Username del usuario
     * @param email    Email del usuario
     * @return Optional con el usuario si existe
     */
    Optional<User> findByUsernameOrEmail(String username, String email);

    /**
     * Busca todos los usuarios con un rol específico.
     * 
     * @param roleId ID del rol
     * @return Lista de usuarios con ese rol
     */
    List<User> findByRoleId(Long roleId);

    /**
     * Busca todos los usuarios activos.
     * 
     * @param isActive Estado activo (true/false)
     * @return Lista de usuarios activos o inactivos
     */
    List<User> findByIsActive(Boolean isActive);

    /**
     * Busca usuarios activos por rol.
     * 
     * @param roleId   ID del rol
     * @param isActive Estado activo
     * @return Lista de usuarios activos con ese rol
     */
    @Query("SELECT u FROM User u WHERE u.role.id = :roleId AND u.isActive = :isActive")
    List<User> findActiveUsersByRole(@Param("roleId") Long roleId, @Param("isActive") Boolean isActive);

    /**
     * Verifica si existe un usuario con el username especificado.
     * 
     * @param username Username a verificar
     * @return true si existe
     */
    boolean existsByUsername(String username);

    /**
     * Verifica si existe un usuario con el email especificado.
     * 
     * @param email Email a verificar
     * @return true si existe
     */
    boolean existsByEmail(String email);
}
