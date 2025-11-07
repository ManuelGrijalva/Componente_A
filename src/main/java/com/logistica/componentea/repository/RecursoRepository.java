package com.logistica.componentea.repository;

import com.logistica.componentea.entity.Recurso;
import com.logistica.componentea.entity.Recurso.TipoRecurso;
import com.logistica.componentea.entity.Recurso.EstadoRecurso;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Repositorio para la entidad Recurso
 */
@Repository
public interface RecursoRepository extends JpaRepository<Recurso, Long> {

    /**
     * Busca recursos por proyecto
     */
    List<Recurso> findByProyectoId(Long proyectoId);

    /**
     * Busca recursos por tipo
     */
    List<Recurso> findByTipoRecurso(TipoRecurso tipoRecurso);

    /**
     * Busca recursos por estado
     */
    List<Recurso> findByEstado(EstadoRecurso estado);

    /**
     * Busca recursos disponibles
     */
    @Query("SELECT r FROM Recurso r WHERE r.estado = 'DISPONIBLE' AND r.cantidadDisponible > 0")
    List<Recurso> findRecursosDisponibles();

    /**
     * Busca recursos por proyecto y tipo
     */
    List<Recurso> findByProyectoIdAndTipoRecurso(Long proyectoId, TipoRecurso tipoRecurso);

    /**
     * Busca recursos por nombre (búsqueda parcial)
     */
    List<Recurso> findByNombreContainingIgnoreCase(String nombre);

    /**
     * Busca recursos por proveedor
     */
    List<Recurso> findByProveedorContainingIgnoreCase(String proveedor);

    /**
     * Busca recursos por rango de costo unitario
     */
    List<Recurso> findByCostoUnitarioBetween(BigDecimal costoMinimo, BigDecimal costoMaximo);

    /**
     * Busca recursos que necesitan reabastecimiento (cantidad disponible baja)
     */
    @Query("SELECT r FROM Recurso r WHERE r.cantidadDisponible <= :umbral AND r.estado = 'DISPONIBLE'")
    List<Recurso> findRecursosConBajoStock(@Param("umbral") Integer umbral);

    /**
     * Busca recursos más utilizados
     */
    @Query("SELECT r FROM Recurso r WHERE r.cantidadUtilizada > 0 ORDER BY r.cantidadUtilizada DESC")
    List<Recurso> findRecursosMasUtilizados(Pageable pageable);

    /**
     * Busca recursos por proyecto con paginación
     */
    Page<Recurso> findByProyectoId(Long proyectoId, Pageable pageable);

    /**
     * Cuenta recursos por tipo
     */
    @Query("SELECT r.tipoRecurso, COUNT(r) FROM Recurso r GROUP BY r.tipoRecurso")
    List<Object[]> countRecursosPorTipo();

    /**
     * Cuenta recursos por estado
     */
    @Query("SELECT r.estado, COUNT(r) FROM Recurso r GROUP BY r.estado")
    List<Object[]> countRecursosPorEstado();

    /**
     * Suma costo total por proyecto
     */
    @Query("SELECT r.proyecto.id, SUM(r.costoTotal) FROM Recurso r GROUP BY r.proyecto.id")
    List<Object[]> sumCostoTotalPorProyecto();

    /**
     * Obtiene estadísticas generales de recursos
     */
    @Query("SELECT " +
           "COUNT(r) as totalRecursos, " +
           "SUM(r.costoTotal) as costoTotal, " +
           "AVG(r.costoUnitario) as costoPromedio, " +
           "SUM(r.cantidad) as cantidadTotal, " +
           "SUM(r.cantidadUtilizada) as cantidadUtilizada " +
           "FROM Recurso r")
    Object[] getEstadisticasGenerales();

    /**
     * Busca recursos por múltiples criterios
     */
    @Query("SELECT r FROM Recurso r WHERE " +
           "(:nombre IS NULL OR LOWER(r.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))) AND " +
           "(:tipoRecurso IS NULL OR r.tipoRecurso = :tipoRecurso) AND " +
           "(:estado IS NULL OR r.estado = :estado) AND " +
           "(:proyectoId IS NULL OR r.proyecto.id = :proyectoId) AND " +
           "(:proveedor IS NULL OR LOWER(r.proveedor) LIKE LOWER(CONCAT('%', :proveedor, '%')))")
    Page<Recurso> findByCriteriosMultiples(@Param("nombre") String nombre,
                                          @Param("tipoRecurso") TipoRecurso tipoRecurso,
                                          @Param("estado") EstadoRecurso estado,
                                          @Param("proyectoId") Long proyectoId,
                                          @Param("proveedor") String proveedor,
                                          Pageable pageable);

    /**
     * Obtiene recursos más costosos
     */
    List<Recurso> findTop10ByOrderByCostoTotalDesc();

    /**
     * Obtiene recursos creados recientemente
     */
    @Query("SELECT r FROM Recurso r ORDER BY r.fechaCreacion DESC")
    List<Recurso> findRecursosRecientes(Pageable pageable);

    /**
     * Busca recursos por proyecto que están agotados o con bajo stock
     */
    @Query("SELECT r FROM Recurso r WHERE r.proyecto.id = :proyectoId AND " +
           "(r.estado = 'AGOTADO' OR r.cantidadDisponible <= :umbral)")
    List<Recurso> findRecursosConProblemasEnProyecto(@Param("proyectoId") Long proyectoId,
                                                    @Param("umbral") Integer umbral);
}
