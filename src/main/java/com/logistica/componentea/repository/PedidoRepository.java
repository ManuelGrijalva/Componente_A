package com.logistica.componentea.repository;

import com.logistica.componentea.entity.Cliente;
import com.logistica.componentea.entity.Pedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad Pedido.
 * Proporciona operaciones de acceso a datos para pedidos.
 */
@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {


    /**
     * Busca un pedido por su número de pedido.
     */
    Optional<Pedido> findByNumeroPedido(String numeroPedido);

    /**
     * Verifica si existe un pedido con el número de pedido dado (excluyendo un ID específico).
     */
    boolean existsByNumeroPedidoAndIdNot(String numeroPedido, Long id);

    /**
     * Verifica si existe un pedido con el número de pedido dado.
     */
    boolean existsByNumeroPedido(String numeroPedido);

    /**
     * Busca pedidos por cliente.
     */
    List<Pedido> findByCliente(Cliente cliente);

    /**
     * Busca pedidos por cliente con paginación.
     */
    Page<Pedido> findByCliente(Cliente cliente, Pageable pageable);

    /**
     * Busca pedidos por cliente ID.
     */
    List<Pedido> findByClienteId(Long clienteId);

    /**
     * Busca pedidos por cliente ID con paginación.
     */
    Page<Pedido> findByClienteId(Long clienteId, Pageable pageable);

    /**
     * Busca pedidos por estado.
     */
    List<Pedido> findByEstado(Pedido.EstadoPedido estado);

    /**
     * Busca pedidos por estado con paginación.
     */
    Page<Pedido> findByEstado(Pedido.EstadoPedido estado, Pageable pageable);

    /**
     * Busca pedidos por prioridad.
     */
    List<Pedido> findByPrioridad(Pedido.PrioridadPedido prioridad);

    /**
     * Busca pedidos por rango de fechas de creación.
     */
    @Query("SELECT p FROM Pedido p WHERE " +
           "p.fechaCreacion BETWEEN :fechaInicio AND :fechaFin")
    List<Pedido> findByFechaCreacionBetween(
            @Param("fechaInicio") LocalDateTime fechaInicio,
            @Param("fechaFin") LocalDateTime fechaFin);

    /**
     * Busca pedidos por rango de fechas de entrega estimada.
     */
    @Query("SELECT p FROM Pedido p WHERE " +
           "p.fechaEntregaEstimada BETWEEN :fechaInicio AND :fechaFin")
    List<Pedido> findByFechaEntregaEstimadaBetween(
            @Param("fechaInicio") LocalDateTime fechaInicio,
            @Param("fechaFin") LocalDateTime fechaFin);

    /**
     * Busca pedidos por rango de precios totales.
     */
    @Query("SELECT p FROM Pedido p WHERE " +
           "p.precioTotal >= :montoMinimo AND p.precioTotal <= :montoMaximo")
    List<Pedido> findByPrecioTotalBetween(
            @Param("montoMinimo") BigDecimal montoMinimo,
            @Param("montoMaximo") BigDecimal montoMaximo);

    /**
     * Busca pedidos por texto en número de pedido, descripción, nombre o apellido del cliente.
     */
    @Query("SELECT p FROM Pedido p WHERE " +
           "LOWER(p.numeroPedido) LIKE LOWER(CONCAT('%', :filtro, '%')) OR " +
           "LOWER(p.descripcion) LIKE LOWER(CONCAT('%', :filtro, '%')) OR " +
           "LOWER(p.cliente.nombre) LIKE LOWER(CONCAT('%', :filtro, '%')) OR " +
           "LOWER(p.cliente.apellido) LIKE LOWER(CONCAT('%', :filtro, '%'))")
    Page<Pedido> buscarPorFiltro(@Param("filtro") String filtro, Pageable pageable);

    /**
     * Cuenta pedidos por estado.
     */
    @Query("SELECT COUNT(p) FROM Pedido p WHERE p.estado = :estado")
    long countByEstado(@Param("estado") Pedido.EstadoPedido estado);

    /**
     * Suma el total de pedidos por cliente.
     */
    @Query("SELECT SUM(p.precioTotal) FROM Pedido p WHERE p.cliente.id = :clienteId")
    BigDecimal sumTotalByClienteId(@Param("clienteId") Long clienteId);

    /**
     * Suma montos de pedidos por estado y rango de fechas.
     */
    @Query("SELECT SUM(p.precioTotal) FROM Pedido p WHERE " +
           "p.estado = :estado AND p.fechaCreacion BETWEEN :fechaInicio AND :fechaFin")
    BigDecimal sumaMontosPorEstadoYFecha(
            @Param("estado") Pedido.EstadoPedido estado,
            @Param("fechaInicio") LocalDateTime fechaInicio,
            @Param("fechaFin") LocalDateTime fechaFin);

    /**
     * Obtiene estadísticas de pedidos.
     */
    @Query("SELECT p.estado as estado, COUNT(p) as cantidad, SUM(p.precioTotal) as total " +
           "FROM Pedido p GROUP BY p.estado")
    List<Object[]> getEstadisticasPorEstado();

    /**
     * Busca pedidos pendientes de entrega.
     */
    @Query("SELECT p FROM Pedido p WHERE p.estado IN ('PENDIENTE', 'PROCESANDO', 'ENVIADO')")
    List<Pedido> findPedidosPendientes();

    /**
     * Busca pedidos con fecha de entrega vencida.
     */
    @Query("SELECT p FROM Pedido p WHERE " +
           "p.fechaEntregaEstimada < :fecha AND p.estado NOT IN ('ENTREGADO', 'CANCELADO')")
    List<Pedido> findPedidosVencidos(@Param("fecha") LocalDateTime fecha);

    /**
     * Obtiene el total de ventas en un rango de fechas.
     */
    @Query("SELECT SUM(p.precioTotal) FROM Pedido p WHERE " +
           "p.fechaCreacion BETWEEN :fechaInicio AND :fechaFin AND " +
           "p.estado != 'CANCELADO'")
    BigDecimal getTotalVentasByFechas(@Param("fechaInicio") LocalDateTime fechaInicio,
                                     @Param("fechaFin") LocalDateTime fechaFin);

    /**
     * Obtiene el total general de ventas.
     */
    @Query("SELECT SUM(p.precioTotal) FROM Pedido p WHERE p.estado != 'CANCELADO'")
    BigDecimal getTotalVentas();
}