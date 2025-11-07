package com.logistica.componentea.repository;

import com.logistica.componentea.entity.Cliente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad Cliente.
 * Proporciona operaciones de acceso a datos para clientes.
 */
@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    /**
     * Busca un cliente por su email.
     */
    Optional<Cliente> findByEmail(String email);

    /**
     * Verifica si existe un cliente con el email dado.
     */
    boolean existsByEmail(String email);

    /**
     * Busca clientes por estado.
     */
    List<Cliente> findByEstado(Cliente.EstadoCliente estado);

    /**
     * Busca clientes por estado con paginación.
     */
    Page<Cliente> findByEstado(Cliente.EstadoCliente estado, Pageable pageable);

    /**
     * Busca clientes por texto en nombre, apellido o email.
     */
    @Query("SELECT c FROM Cliente c WHERE " +
           "LOWER(c.nombre) LIKE LOWER(CONCAT('%', :filtro, '%')) OR " +
           "LOWER(c.apellido) LIKE LOWER(CONCAT('%', :filtro, '%')) OR " +
           "LOWER(c.email) LIKE LOWER(CONCAT('%', :filtro, '%'))")
    Page<Cliente> buscarPorFiltro(@Param("filtro") String filtro, Pageable pageable);

    /**
     * Busca clientes por ciudad (case insensitive).
     */
    @Query("SELECT c FROM Cliente c WHERE " +
           "LOWER(c.ciudad) = LOWER(:ciudad)")
    List<Cliente> findByCiudadIgnoreCase(@Param("ciudad") String ciudad);

    /**
     * Busca clientes por país (case insensitive).
     */
    @Query("SELECT c FROM Cliente c WHERE " +
           "LOWER(c.pais) = LOWER(:pais)")
    List<Cliente> findByPaisIgnoreCase(@Param("pais") String pais);

    /**
     * Cuenta el número de clientes por estado.
     */
    @Query("SELECT COUNT(c) FROM Cliente c WHERE c.estado = :estado")
    long countByEstado(@Param("estado") Cliente.EstadoCliente estado);
}