package com.logistica.componentea.service;

import com.logistica.componentea.dto.ClienteCreateDTO;
import com.logistica.componentea.dto.ClienteResponseDTO;
import com.logistica.componentea.entity.Cliente;
import com.logistica.componentea.exception.ResourceAlreadyExistsException;
import com.logistica.componentea.exception.ResourceNotFoundException;
import com.logistica.componentea.mapper.ClienteMapper;
import com.logistica.componentea.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio para gestión de clientes
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;

    /**
     * Crear un nuevo cliente
     */
    public ClienteResponseDTO crearCliente(ClienteCreateDTO clienteCreateDTO) {
        log.info("Creando cliente con email: {}", clienteCreateDTO.getEmail());

        // Verificar que el email no exista
        if (clienteRepository.existsByEmail(clienteCreateDTO.getEmail())) {
            throw ResourceAlreadyExistsException.clienteEmail(clienteCreateDTO.getEmail());
        }

        Cliente cliente = clienteMapper.toEntity(clienteCreateDTO);
        Cliente clienteGuardado = clienteRepository.save(cliente);

        log.info("Cliente creado exitosamente con ID: {}", clienteGuardado.getId());
        return clienteMapper.toResponseDTO(clienteGuardado);
    }

    /**
     * Obtener cliente por ID
     */
    @Transactional(readOnly = true)
    public ClienteResponseDTO obtenerClientePorId(Long id) {
        log.debug("Buscando cliente con ID: {}", id);

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.cliente(id));

        return clienteMapper.toResponseDTO(cliente);
    }

    /**
     * Obtener cliente por email
     */
    @Transactional(readOnly = true)
    public ClienteResponseDTO obtenerClientePorEmail(String email) {
        log.debug("Buscando cliente con email: {}", email);

        Cliente cliente = clienteRepository.findByEmail(email)
                .orElseThrow(() -> ResourceNotFoundException.clienteByEmail(email));

        return clienteMapper.toResponseDTO(cliente);
    }

    /**
     * Obtener todos los clientes con paginación
     */
    @Transactional(readOnly = true)
    public Page<ClienteResponseDTO> obtenerTodosLosClientes(Pageable pageable) {
        log.debug("Obteniendo todos los clientes con paginación: {}", pageable);

        Page<Cliente> clientes = clienteRepository.findAll(pageable);
        return clientes.map(clienteMapper::toResponseDTO);
    }

    /**
     * Buscar clientes por filtro de texto
     */
    @Transactional(readOnly = true)
    public Page<ClienteResponseDTO> buscarClientesPorFiltro(String filtro, Pageable pageable) {
        log.debug("Buscando clientes con filtro: {} y paginación: {}", filtro, pageable);

        Page<Cliente> clientes = clienteRepository.buscarPorFiltro(filtro, pageable);
        return clientes.map(clienteMapper::toResponseDTO);
    }

    /**
     * Obtener clientes por estado
     */
    @Transactional(readOnly = true)
    public Page<ClienteResponseDTO> obtenerClientesPorEstado(Cliente.EstadoCliente estado, Pageable pageable) {
        log.debug("Obteniendo clientes con estado: {} y paginación: {}", estado, pageable);

        Page<Cliente> clientes = clienteRepository.findByEstado(estado, pageable);
        return clientes.map(clienteMapper::toResponseDTO);
    }

    /**
     * Obtener clientes por ciudad
     */
    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> obtenerClientesPorCiudad(String ciudad) {
        log.debug("Obteniendo clientes de la ciudad: {}", ciudad);

        List<Cliente> clientes = clienteRepository.findByCiudadIgnoreCase(ciudad);
        return clienteMapper.toResponseDTOList(clientes);
    }

    /**
     * Obtener clientes por país
     */
    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> obtenerClientesPorPais(String pais) {
        log.debug("Obteniendo clientes del país: {}", pais);

        List<Cliente> clientes = clienteRepository.findByPaisIgnoreCase(pais);
        return clienteMapper.toResponseDTOList(clientes);
    }

    /**
     * Actualizar cliente
     */
    public ClienteResponseDTO actualizarCliente(Long id, ClienteCreateDTO clienteCreateDTO) {
        log.info("Actualizando cliente con ID: {}", id);

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.cliente(id));

        // Verificar que el email no esté en uso por otro cliente
        if (!cliente.getEmail().equals(clienteCreateDTO.getEmail()) &&
            clienteRepository.existsByEmail(clienteCreateDTO.getEmail())) {
            throw ResourceAlreadyExistsException.clienteEmail(clienteCreateDTO.getEmail());
        }

        clienteMapper.updateEntity(cliente, clienteCreateDTO);
        Cliente clienteActualizado = clienteRepository.save(cliente);

        log.info("Cliente actualizado exitosamente con ID: {}", clienteActualizado.getId());
        return clienteMapper.toResponseDTO(clienteActualizado);
    }

    /**
     * Cambiar estado del cliente
     */
    public ClienteResponseDTO cambiarEstadoCliente(Long id, Cliente.EstadoCliente nuevoEstado) {
        log.info("Cambiando estado del cliente ID: {} a {}", id, nuevoEstado);

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.cliente(id));

        cliente.setEstado(nuevoEstado);
        Cliente clienteActualizado = clienteRepository.save(cliente);

        log.info("Estado del cliente cambiado exitosamente");
        return clienteMapper.toResponseDTO(clienteActualizado);
    }

    /**
     * Eliminar cliente (soft delete cambiando estado a INACTIVO)
     */
    public void eliminarCliente(Long id) {
        log.info("Eliminando cliente con ID: {}", id);

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.cliente(id));

        cliente.setEstado(Cliente.EstadoCliente.INACTIVO);
        clienteRepository.save(cliente);

        log.info("Cliente marcado como inactivo exitosamente");
    }

    /**
     * Obtener estadísticas de clientes por estado
     */
    @Transactional(readOnly = true)
    public long contarClientesPorEstado(Cliente.EstadoCliente estado) {
        log.debug("Contando clientes con estado: {}", estado);

        return clienteRepository.countByEstado(estado);
    }

    /**
     * Verificar si existe cliente por email
     */
    @Transactional(readOnly = true)
    public boolean existeClientePorEmail(String email) {
        return clienteRepository.existsByEmail(email);
    }
}