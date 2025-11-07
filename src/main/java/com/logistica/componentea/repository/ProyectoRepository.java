package com.logistica.componentea.repository;

import com.logistica.componentea.entity.Proyecto;
import com.logistica.componentea.entity.Proyecto.EstadoProyecto;
import com.logistica.componentea.entity.Proyecto.PrioridadProyecto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad Proyecto
 */
@Repository
public interface ProyectoRepository extends JpaRepository<Proyecto, Long> {

    /**
     * Busca proyecto por código único
     */
    Optional<Proyecto> findByCodigoProyecto(String codigoProyecto);

    /**
     * Verifica si existe un proyecto con el código dado
     */
    boolean existsByCodigoProyecto(String codigoProyecto);

    /**
     * Busca proyectos por estado
     */
    List<Proyecto> findByEstado(EstadoProyecto estado);

    /**
     * Busca proyectos por prioridad
     */
    List<Proyecto> findByPrioridad(PrioridadProyecto prioridad);

    /**
     * Busca proyectos por cliente responsable
     */
    List<Proyecto> findByClienteResponsableContainingIgnoreCase(String clienteResponsable);

    /**
     * Busca proyectos activos (no cancelados ni completados)
     */
    @Query("SELECT p FROM Proyecto p WHERE p.estado NOT IN ('CANCELADO', 'COMPLETADO')")
    List<Proyecto> findProyectosActivos();

    /**
     * Busca proyectos por rango de fechas de inicio
     */
    List<Proyecto> findByFechaInicioBetween(LocalDate fechaInicio, LocalDate fechaFin);

    /**
     * Busca proyectos por rango de presupuesto
     */
    List<Proyecto> findByPresupuestoTotalBetween(BigDecimal minimo, BigDecimal maximo);

    /**
     * Busca proyectos que están fuera de presupuesto
     */
    @Query("SELECT p FROM Proyecto p WHERE p.presupuestoGastado > p.presupuestoTotal")
    List<Proyecto> findProyectosFueraDePresupuesto();

    /**
     * Busca proyectos próximos a vencer (fecha fin en los próximos días)
     */
    @Query("SELECT p FROM Proyecto p WHERE p.fechaFin BETWEEN :fechaActual AND :fechaLimite AND p.estado = 'EN_CURSO'")
    List<Proyecto> findProyectosProximosAVencer(@Param("fechaActual") LocalDate fechaActual,
                                               @Param("fechaLimite") LocalDate fechaLimite);

    /**
     * Cuenta proyectos por estado
     */
    @Query("SELECT p.estado, COUNT(p) FROM Proyecto p GROUP BY p.estado")
    List<Object[]> countProyectosPorEstado();

    /**
     * Suma total de presupuestos por estado
     */
    @Query("SELECT p.estado, SUM(p.presupuestoTotal) FROM Proyecto p GROUP BY p.estado")
    List<Object[]> sumPresupuestoPorEstado();

    /**
     * Obtiene estadísticas generales de proyectos
     */
    @Query("SELECT " +
           "COUNT(p) as totalProyectos, " +
           "SUM(p.presupuestoTotal) as presupuestoTotal, " +
           "SUM(p.presupuestoGastado) as presupuestoGastado, " +
           "AVG(p.presupuestoTotal) as presupuestoPromedio " +
           "FROM Proyecto p")
    Object[] getEstadisticasGenerales();

    /**
     * Busca proyectos con paginación
     */
    Page<Proyecto> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);

    /**
     * Busca proyectos por múltiples criterios
     */
    @Query("SELECT p FROM Proyecto p WHERE " +
           "(:nombre IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))) AND " +
           "(:estado IS NULL OR p.estado = :estado) AND " +
           "(:prioridad IS NULL OR p.prioridad = :prioridad) AND " +
           "(:clienteResponsable IS NULL OR LOWER(p.clienteResponsable) LIKE LOWER(CONCAT('%', :clienteResponsable, '%')))")
    Page<Proyecto> findByCriteriosMultiples(@Param("nombre") String nombre,
                                           @Param("estado") EstadoProyecto estado,
                                           @Param("prioridad") PrioridadProyecto prioridad,
                                           @Param("clienteResponsable") String clienteResponsable,
                                           Pageable pageable);

    /**
     * Obtiene los proyectos más costosos
     */
    List<Proyecto> findTop10ByOrderByPresupuestoTotalDesc();

    /**
     * Obtiene proyectos creados recientemente
     */
    @Query("SELECT p FROM Proyecto p ORDER BY p.fechaCreacion DESC")
    List<Proyecto> findProyectosRecientes(Pageable pageable);
}
