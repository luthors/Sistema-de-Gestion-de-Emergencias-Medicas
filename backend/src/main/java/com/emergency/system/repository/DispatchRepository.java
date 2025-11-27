package com.emergency.system.repository;

import com.emergency.system.model.entity.Dispatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad Dispatch.
 * 
 * <p>
 * Proporciona operaciones CRUD y consultas personalizadas para despachos de
 * ambulancias.
 * </p>
 * 
 * <p>
 * <b>Métricas y Reportes:</b>
 * </p>
 * <p>
 * Este repositorio incluye consultas para generar métricas de desempeño
 * como tiempos de respuesta promedio y eficiencia de despachos.
 * </p>
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Repository
public interface DispatchRepository extends JpaRepository<Dispatch, Long> {

    /**
     * Busca todos los despachos de una emergencia específica.
     * Una emergencia puede tener múltiples despachos si se reasigna.
     * 
     * @param emergencyId ID de la emergencia
     * @return Lista de despachos de esa emergencia
     */
    List<Dispatch> findByEmergencyId(Long emergencyId);

    /**
     * Busca el despacho activo (más reciente) de una emergencia.
     * 
     * @param emergencyId ID de la emergencia
     * @return Optional con el despacho más reciente
     */
    @Query("SELECT d FROM Dispatch d WHERE d.emergency.id = :emergencyId ORDER BY d.assignedAt DESC LIMIT 1")
    Optional<Dispatch> findLatestDispatchByEmergency(@Param("emergencyId") Long emergencyId);

    /**
     * Busca todos los despachos de una ambulancia específica.
     * 
     * @param ambulanceId ID de la ambulancia
     * @return Lista de despachos de esa ambulancia
     */
    List<Dispatch> findByAmbulanceId(Long ambulanceId);

    /**
     * Busca despachos realizados por un despachador específico.
     * 
     * @param userId ID del usuario (despachador)
     * @return Lista de despachos realizados por ese usuario
     */
    List<Dispatch> findByAssignedById(Long userId);

    /**
     * Busca despachos en un rango de fechas.
     * 
     * @param startDate Fecha de inicio
     * @param endDate   Fecha de fin
     * @return Lista de despachos en ese rango
     */
    List<Dispatch> findByAssignedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Busca despachos completados (con tiempo real de llegada).
     * 
     * @return Lista de despachos completados
     */
    @Query("SELECT d FROM Dispatch d WHERE d.actualArrivalTime IS NOT NULL ORDER BY d.assignedAt DESC")
    List<Dispatch> findCompletedDispatches();

    /**
     * Busca despachos pendientes (sin tiempo real de llegada).
     * 
     * @return Lista de despachos pendientes
     */
    @Query("SELECT d FROM Dispatch d WHERE d.actualArrivalTime IS NULL ORDER BY d.assignedAt ASC")
    List<Dispatch> findPendingDispatches();

    /**
     * Calcula el tiempo de respuesta promedio en segundos.
     * 
     * @return Tiempo promedio en segundos
     */
    @Query("SELECT AVG(d.responseTimeSeconds) FROM Dispatch d WHERE d.responseTimeSeconds IS NOT NULL")
    Double calculateAverageResponseTime();

    /**
     * Calcula el tiempo de respuesta promedio por ambulancia.
     * 
     * @param ambulanceId ID de la ambulancia
     * @return Tiempo promedio en segundos
     */
    @Query("SELECT AVG(d.responseTimeSeconds) FROM Dispatch d WHERE d.ambulance.id = :ambulanceId AND d.responseTimeSeconds IS NOT NULL")
    Double calculateAverageResponseTimeByAmbulance(@Param("ambulanceId") Long ambulanceId);

    /**
     * Cuenta despachos completados en un rango de fechas.
     * 
     * @param startDate Fecha de inicio
     * @param endDate   Fecha de fin
     * @return Número de despachos completados
     */
    @Query("SELECT COUNT(d) FROM Dispatch d WHERE d.actualArrivalTime IS NOT NULL AND d.assignedAt BETWEEN :startDate AND :endDate")
    long countCompletedDispatchesBetween(@Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}
