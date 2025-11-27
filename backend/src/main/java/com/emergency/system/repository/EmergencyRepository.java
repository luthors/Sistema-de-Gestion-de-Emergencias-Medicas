package com.emergency.system.repository;

import com.emergency.system.model.entity.Emergency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad Emergency.
 * 
 * <p>
 * Proporciona operaciones CRUD y consultas personalizadas para emergencias
 * médicas.
 * </p>
 * 
 * <p>
 * <b>Consultas Importantes:</b>
 * </p>
 * <ul>
 * <li>Búsqueda por código único</li>
 * <li>Filtrado por estado y prioridad</li>
 * <li>Búsqueda de emergencias activas</li>
 * <li>Búsqueda por rango de fechas</li>
 * </ul>
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Repository
public interface EmergencyRepository extends JpaRepository<Emergency, Long> {

    /**
     * Busca una emergencia por su código único.
     * 
     * @param code Código de la emergencia (ej: EMG-20241126-001)
     * @return Optional con la emergencia si existe
     */
    Optional<Emergency> findByCode(String code);

    /**
     * Busca todas las emergencias con un estado específico.
     * 
     * @param status Estado de la emergencia
     * @return Lista de emergencias con ese estado
     */
    List<Emergency> findByStatus(Emergency.Status status);

    /**
     * Busca todas las emergencias con una prioridad específica.
     * 
     * @param priority Prioridad de la emergencia
     * @return Lista de emergencias con esa prioridad
     */
    List<Emergency> findByPriority(Emergency.Priority priority);

    /**
     * Busca emergencias por estado y prioridad.
     * 
     * @param status   Estado de la emergencia
     * @param priority Prioridad de la emergencia
     * @return Lista de emergencias que coinciden
     */
    List<Emergency> findByStatusAndPriority(Emergency.Status status, Emergency.Priority priority);

    /**
     * Busca todas las emergencias activas (no completadas ni canceladas).
     * 
     * @return Lista de emergencias activas
     */
    @Query("SELECT e FROM Emergency e WHERE e.status NOT IN ('COMPLETED', 'CANCELLED') ORDER BY e.priority DESC, e.createdAt ASC")
    List<Emergency> findActiveEmergencies();

    /**
     * Busca emergencias críticas pendientes de asignación.
     * 
     * @return Lista de emergencias críticas pendientes
     */
    @Query("SELECT e FROM Emergency e WHERE e.priority = 'CRITICAL' AND e.status = 'PENDING' ORDER BY e.createdAt ASC")
    List<Emergency> findCriticalPendingEmergencies();

    /**
     * Busca emergencias creadas en un rango de fechas.
     * 
     * @param startDate Fecha de inicio
     * @param endDate   Fecha de fin
     * @return Lista de emergencias en ese rango
     */
    List<Emergency> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Busca emergencias creadas por un usuario específico.
     * 
     * @param userId ID del usuario (operador)
     * @return Lista de emergencias creadas por ese usuario
     */
    List<Emergency> findByCreatedById(Long userId);

    /**
     * Cuenta emergencias por estado.
     * 
     * @param status Estado de la emergencia
     * @return Número de emergencias con ese estado
     */
    long countByStatus(Emergency.Status status);

    /**
     * Cuenta emergencias activas.
     * 
     * @return Número de emergencias activas
     */
    @Query("SELECT COUNT(e) FROM Emergency e WHERE e.status NOT IN ('COMPLETED', 'CANCELLED')")
    long countActiveEmergencies();

    /**
     * Verifica si existe una emergencia con el código especificado.
     * 
     * @param code Código de la emergencia
     * @return true si existe
     */
    boolean existsByCode(String code);
}
