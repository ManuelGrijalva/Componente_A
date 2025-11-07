package com.logistica.componentea.service;

import com.logistica.componentea.dto.PedidoCreateDTO;
import com.logistica.componentea.dto.PedidoResponseDTO;
import com.logistica.componentea.entity.Cliente;
import com.logistica.componentea.entity.Pedido;
import com.logistica.componentea.exception.BusinessException;
import com.logistica.componentea.exception.ResourceAlreadyExistsException;
import com.logistica.componentea.exception.ResourceNotFoundException;
import com.logistica.componentea.mapper.PedidoMapper;
import com.logistica.componentea.repository.ClienteRepository;
import com.logistica.componentea.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio para gestión de pedidos
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final PedidoMapper pedidoMapper;

    /**
     * Crear un nuevo pedido
     */
    public PedidoResponseDTO crearPedido(PedidoCreateDTO pedidoCreateDTO) {
        log.info("Creando pedido número: {}", pedidoCreateDTO.getNumeroPedido());

        // Verificar que el número de pedido no exista
        if (pedidoRepository.existsByNumeroPedido(pedidoCreateDTO.getNumeroPedido())) {
            throw ResourceAlreadyExistsException.pedidoNumero(pedidoCreateDTO.getNumeroPedido());
        }

        // Obtener y validar cliente
        Cliente cliente = clienteRepository.findById(pedidoCreateDTO.getClienteId())
                .orElseThrow(() -> ResourceNotFoundException.cliente(pedidoCreateDTO.getClienteId()));

        // Validar que el cliente esté activo
        if (cliente.getEstado() != Cliente.EstadoCliente.ACTIVO) {
            throw BusinessException.clienteInactivo(cliente.getId());
        }

        Pedido pedido = pedidoMapper.toEntity(pedidoCreateDTO, cliente);
        Pedido pedidoGuardado = pedidoRepository.save(pedido);

        log.info("Pedido creado exitosamente con ID: {}", pedidoGuardado.getId());
        return pedidoMapper.toResponseDTO(pedidoGuardado);
    }

    /**
     * Obtener pedido por ID
     */
    @Transactional(readOnly = true)
    public PedidoResponseDTO obtenerPedidoPorId(Long id) {
        log.debug("Buscando pedido con ID: {}", id);

        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.pedido(id));

        return pedidoMapper.toResponseDTO(pedido);
    }

    /**
     * Obtener pedido por número
     */
    @Transactional(readOnly = true)
    public PedidoResponseDTO obtenerPedidoPorNumero(String numeroPedido) {
        log.debug("Buscando pedido con número: {}", numeroPedido);

        Pedido pedido = pedidoRepository.findByNumeroPedido(numeroPedido)
                .orElseThrow(() -> ResourceNotFoundException.pedidoByNumero(numeroPedido));

        return pedidoMapper.toResponseDTO(pedido);
    }

    /**
     * Obtener todos los pedidos con paginación
     */
    @Transactional(readOnly = true)
    public Page<PedidoResponseDTO> obtenerTodosLosPedidos(Pageable pageable) {
        log.debug("Obteniendo todos los pedidos con paginación: {}", pageable);

        Page<Pedido> pedidos = pedidoRepository.findAll(pageable);
        return pedidos.map(pedidoMapper::toResponseDTO);
    }

    /**
     * Buscar pedidos por filtro de texto
     */
    @Transactional(readOnly = true)
    public Page<PedidoResponseDTO> buscarPedidosPorFiltro(String filtro, Pageable pageable) {
        log.debug("Buscando pedidos con filtro: {} y paginación: {}", filtro, pageable);

        Page<Pedido> pedidos = pedidoRepository.buscarPorFiltro(filtro, pageable);
        return pedidos.map(pedidoMapper::toResponseDTO);
    }

    /**
     * Obtener pedidos por cliente
     */
    @Transactional(readOnly = true)
    public Page<PedidoResponseDTO> obtenerPedidosPorCliente(Long clienteId, Pageable pageable) {
        log.debug("Obteniendo pedidos del cliente ID: {} con paginación: {}", clienteId, pageable);

        // Verificar que el cliente existe
        if (!clienteRepository.existsById(clienteId)) {
            throw ResourceNotFoundException.cliente(clienteId);
        }

        Page<Pedido> pedidos = pedidoRepository.findByClienteId(clienteId, pageable);
        return pedidos.map(pedidoMapper::toResponseDTO);
    }

    /**
     * Obtener pedidos por estado
     */
    @Transactional(readOnly = true)
    public Page<PedidoResponseDTO> obtenerPedidosPorEstado(Pedido.EstadoPedido estado, Pageable pageable) {
        log.debug("Obteniendo pedidos con estado: {} y paginación: {}", estado, pageable);

        Page<Pedido> pedidos = pedidoRepository.findByEstado(estado, pageable);
        return pedidos.map(pedidoMapper::toResponseDTO);
    }

    /**
     * Obtener pedidos por prioridad
     */
    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> obtenerPedidosPorPrioridad(Pedido.PrioridadPedido prioridad) {
        log.debug("Obteniendo pedidos con prioridad: {}", prioridad);

        List<Pedido> pedidos = pedidoRepository.findByPrioridad(prioridad);
        return pedidoMapper.toResponseDTOList(pedidos);
    }

    /**
     * Obtener pedidos por rango de fechas
     */
    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> obtenerPedidosPorRangoFechas(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        log.debug("Obteniendo pedidos entre {} y {}", fechaInicio, fechaFin);

        List<Pedido> pedidos = pedidoRepository.findByFechaCreacionBetween(fechaInicio, fechaFin);
        return pedidoMapper.toResponseDTOList(pedidos);
    }

    /**
     * Obtener pedidos por rango de precios
     */
    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> obtenerPedidosPorRangoPrecios(BigDecimal montoMinimo, BigDecimal montoMaximo) {
        log.debug("Obteniendo pedidos entre {} y {}", montoMinimo, montoMaximo);

        List<Pedido> pedidos = pedidoRepository.findByPrecioTotalBetween(montoMinimo, montoMaximo);
        return pedidoMapper.toResponseDTOList(pedidos);
    }

    /**
     * Actualizar pedido
     */
    public PedidoResponseDTO actualizarPedido(Long id, PedidoCreateDTO pedidoCreateDTO) {
        log.info("Actualizando pedido con ID: {}", id);

        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.pedido(id));

        // Validar que el pedido se pueda modificar
        if (pedido.getEstado() == Pedido.EstadoPedido.ENTREGADO ||
            pedido.getEstado() == Pedido.EstadoPedido.CANCELADO) {
            throw BusinessException.pedidoNoModificable(pedido.getNumeroPedido());
        }

        // Verificar que el número de pedido no esté en uso por otro pedido
        if (!pedido.getNumeroPedido().equals(pedidoCreateDTO.getNumeroPedido()) &&
            pedidoRepository.existsByNumeroPedido(pedidoCreateDTO.getNumeroPedido())) {
            throw ResourceAlreadyExistsException.pedidoNumero(pedidoCreateDTO.getNumeroPedido());
        }

        // Obtener cliente si ha cambiado
        Cliente cliente = null;
        if (!pedido.getCliente().getId().equals(pedidoCreateDTO.getClienteId())) {
            cliente = clienteRepository.findById(pedidoCreateDTO.getClienteId())
                    .orElseThrow(() -> ResourceNotFoundException.cliente(pedidoCreateDTO.getClienteId()));

            if (cliente.getEstado() != Cliente.EstadoCliente.ACTIVO) {
                throw BusinessException.clienteInactivo(cliente.getId());
            }
        }

        pedidoMapper.updateEntity(pedido, pedidoCreateDTO, cliente);
        Pedido pedidoActualizado = pedidoRepository.save(pedido);

        log.info("Pedido actualizado exitosamente con ID: {}", pedidoActualizado.getId());
        return pedidoMapper.toResponseDTO(pedidoActualizado);
    }

    /**
     * Cambiar estado del pedido
     */
    public PedidoResponseDTO cambiarEstadoPedido(Long id, Pedido.EstadoPedido nuevoEstado) {
        log.info("Cambiando estado del pedido ID: {} a {}", id, nuevoEstado);

        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.pedido(id));

        // Validar transición de estado
        validarTransicionEstado(pedido.getEstado(), nuevoEstado);

        pedido.setEstado(nuevoEstado);
        
        // Si el pedido se marca como entregado, establecer fecha de entrega real
        if (nuevoEstado == Pedido.EstadoPedido.ENTREGADO && pedido.getFechaEntregaReal() == null) {
            pedido.setFechaEntregaReal(LocalDateTime.now());
        }

        Pedido pedidoActualizado = pedidoRepository.save(pedido);

        log.info("Estado del pedido cambiado exitosamente");
        return pedidoMapper.toResponseDTO(pedidoActualizado);
    }

    /**
     * Cancelar pedido
     */
    public PedidoResponseDTO cancelarPedido(Long id) {
        log.info("Cancelando pedido con ID: {}", id);

        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.pedido(id));

        if (pedido.getEstado() == Pedido.EstadoPedido.ENTREGADO) {
            throw BusinessException.cambioEstadoInvalido(
                pedido.getEstado().toString(),
                Pedido.EstadoPedido.CANCELADO.toString()
            );
        }

        pedido.setEstado(Pedido.EstadoPedido.CANCELADO);
        Pedido pedidoActualizado = pedidoRepository.save(pedido);

        log.info("Pedido cancelado exitosamente");
        return pedidoMapper.toResponseDTO(pedidoActualizado);
    }

    /**
     * Obtener pedidos vencidos
     */
    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> obtenerPedidosVencidos() {
        log.debug("Obteniendo pedidos vencidos");

        List<Pedido> pedidos = pedidoRepository.findPedidosVencidos(LocalDateTime.now());
        return pedidoMapper.toResponseDTOList(pedidos);
    }

    /**
     * Obtener estadísticas de pedidos por estado
     */
    @Transactional(readOnly = true)
    public long contarPedidosPorEstado(Pedido.EstadoPedido estado) {
        log.debug("Contando pedidos con estado: {}", estado);

        return pedidoRepository.countByEstado(estado);
    }

    /**
     * Obtener total de ventas por rango de fechas
     */
    @Transactional(readOnly = true)
    public BigDecimal obtenerTotalVentasPorFechas(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        log.debug("Calculando total de ventas entre {} y {}", fechaInicio, fechaFin);

        BigDecimal total = pedidoRepository.getTotalVentasByFechas(fechaInicio, fechaFin);
        return total != null ? total : BigDecimal.ZERO;
    }

    /**
     * Contar total de pedidos
     */
    @Transactional(readOnly = true)
    public Long contarTotalPedidos() {
        log.debug("Contando total de pedidos");
        return pedidoRepository.count();
    }

    /**
     * Obtener total de ventas general
     */
    @Transactional(readOnly = true)
    public BigDecimal obtenerTotalVentas() {
        log.debug("Calculando total de ventas general");
        BigDecimal total = pedidoRepository.getTotalVentas();
        return total != null ? total : BigDecimal.ZERO;
    }

    /**
     * Validar transición de estado del pedido
     */
    private void validarTransicionEstado(Pedido.EstadoPedido estadoActual, Pedido.EstadoPedido estadoNuevo) {
        // Reglas de negocio para transiciones de estado
        switch (estadoActual) {
            case PENDIENTE:
                if (estadoNuevo != Pedido.EstadoPedido.CONFIRMADO &&
                    estadoNuevo != Pedido.EstadoPedido.CANCELADO) {
                    throw BusinessException.cambioEstadoInvalido(estadoActual.toString(), estadoNuevo.toString());
                }
                break;
            case CONFIRMADO:
                if (estadoNuevo != Pedido.EstadoPedido.EN_PROCESO &&
                    estadoNuevo != Pedido.EstadoPedido.CANCELADO) {
                    throw BusinessException.cambioEstadoInvalido(estadoActual.toString(), estadoNuevo.toString());
                }
                break;
            case EN_PROCESO:
                if (estadoNuevo != Pedido.EstadoPedido.ENVIADO &&
                    estadoNuevo != Pedido.EstadoPedido.CANCELADO) {
                    throw BusinessException.cambioEstadoInvalido(estadoActual.toString(), estadoNuevo.toString());
                }
                break;
            case ENVIADO:
                if (estadoNuevo != Pedido.EstadoPedido.ENTREGADO) {
                    throw BusinessException.cambioEstadoInvalido(estadoActual.toString(), estadoNuevo.toString());
                }
                break;
            case ENTREGADO:
            case CANCELADO:
                throw BusinessException.cambioEstadoInvalido(estadoActual.toString(), estadoNuevo.toString());
        }
    }
}
