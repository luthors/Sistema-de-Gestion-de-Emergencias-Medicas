package com.emergency.system.repository;

import com.emergency.system.model.entity.Ambulance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad Ambulance.
 * 
 * <p>
 * Proporciona operaciones CRUD y consultas personalizadas para ambulancias.
 * </p>
 * 
 * <p>
 * <b>Concurrencia:</b>
 * </p>
 * <p>
 * Incluye métodos con <b>Pessimistic Locking</b> para operaciones críticas
 * como la asignación de ambulancias, donde es crucial evitar asignaciones
 * dobles.
 * </p>
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Repository
public interface AmbulanceRepository extends JpaRepository<Ambulance, Long> {

    /**
     * Busca una ambulancia por su código.
     * 
     * @param code Código de la ambulancia (ej: AMB-001)
     * @return Optional con la ambulancia si existe
     */
    Optional<Ambulance> findByCode(String code);

    /**
     * Busca una ambulancia por su placa.
     * 
     * @param licensePlate Placa del vehículo
     * @return Optional con la ambulancia si existe
     */
    Optional<Ambulance> findByLicensePlate(String licensePlate);

    /**
     * Busca todas las ambulancias con un estado específico.
     * 
     * @param status Estado de la ambulancia
     * @return Lista de ambulancias con ese estado
     */
    List<Ambulance> findByStatus(Ambulance.Status status);

    /**
     * Busca todas las ambulancias disponibles para asignación.
     * Incluye solo ambulancias activas en estado AVAILABLE.
     * 
     * @return Lista de ambulancias disponibles
     */
    @Query("SELECT a FROM Ambulance a WHERE a.isActive = true AND a.status = 'AVAILABLE' ORDER BY a.code")
    List<Ambulance> findAvailableAmbulances();

    /**
     * Busca una ambulancia disponible por ID con Pessimistic Lock.
     * 
     * <p>
     * <b>IMPORTANTE:</b> Este método usa <b>Pessimistic Write Lock</b> para
     * prevenir que dos despachadores asignen la misma ambulancia simultáneamente.
     * </p>
     * 
     * <p>
     * El lock se mantiene hasta que la transacción se complete (commit o rollback).
     * </p>
     * 
     * @param id ID de la ambulancia
     * @return Optional con la ambulancia bloqueada
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Ambulance a WHERE a.id = :id AND a.isActive = true AND a.status = 'AVAILABLE'")
    Optional<Ambulance> findAvailableAmbulanceByIdWithLock(@Param("id") Long id);

    /**
     * Busca ambulancias por tipo.
     * 
     * @param typeId ID del tipo de ambulancia
     * @return Lista de ambulancias de ese tipo
     */
    List<Ambulance> findByTypeId(Long typeId);

    /**
     * Busca ambulancias activas por tipo.
     * 
     * @param typeId   ID del tipo de ambulancia
     * @param isActive Estado activo
     * @return Lista de ambulancias activas de ese tipo
     */
    List<Ambulance> findByTypeIdAndIsActive(Long typeId, Boolean isActive);

    /**
     * Cuenta ambulancias por estado.
     * 
     * @param status Estado de la ambulancia
     * @return Número de ambulancias con ese estado
     */
    long countByStatus(Ambulance.Status status);

    /**
     * Cuenta ambulancias disponibles.
     * 
     * @return Número de ambulancias disponibles
     */
    @Query("SELECT COUNT(a) FROM Ambulance a WHERE a.isActive = true AND a.status = 'AVAILABLE'")
    long countAvailableAmbulances();

    /**
     * Verifica si existe una ambulancia con el código especificado.
     * 
     * @param code Código de la ambulancia
     * @return true si existe
     */
    boolean existsByCode(String code);

    /**
     * Verifica si existe una ambulancia con la placa especificada.
     * 
     * @param licensePlate Placa del vehículo
     * @return true si existe
     */
    boolean existsByLicensePlate(String licensePlate);
}
