package com.logistica.componentea.mapper;

import com.logistica.componentea.dto.PedidoCreateDTO;
import com.logistica.componentea.dto.PedidoResponseDTO;
import com.logistica.componentea.entity.Cliente;
import com.logistica.componentea.entity.Pedido;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper para conversiones entre entidad Pedido y DTOs
 */
@Component
public class PedidoMapper {

    @Autowired
    private ClienteMapper clienteMapper;

    /**
     * Convierte de PedidoCreateDTO a entidad Pedido
     */
    public Pedido toEntity(PedidoCreateDTO dto, Cliente cliente) {
        if (dto == null) {
            return null;
        }

        return Pedido.builder()
                .numeroPedido(dto.getNumeroPedido())
                .cliente(cliente)
                .descripcion(dto.getDescripcion())
                .cantidad(dto.getCantidad())
                .precioUnitario(dto.getPrecioUnitario())
                .estado(dto.getEstado() != null ? dto.getEstado() : Pedido.EstadoPedido.PENDIENTE)
                .prioridad(dto.getPrioridad() != null ? dto.getPrioridad() : Pedido.PrioridadPedido.MEDIA)
                .direccionEntrega(dto.getDireccionEntrega())
                .fechaEntregaEstimada(dto.getFechaEntregaEstimada())
                .observaciones(dto.getObservaciones())
                .build();
    }

    /**
     * Convierte de entidad Pedido a PedidoResponseDTO
     */
    public PedidoResponseDTO toResponseDTO(Pedido pedido) {
        if (pedido == null) {
            return null;
        }

        return PedidoResponseDTO.builder()
                .id(pedido.getId())
                .numeroPedido(pedido.getNumeroPedido())
                .cliente(clienteMapper.toSimpleResponseDTO(pedido.getCliente()))
                .descripcion(pedido.getDescripcion())
                .cantidad(pedido.getCantidad())
                .precioUnitario(pedido.getPrecioUnitario())
                .precioTotal(pedido.getPrecioTotal())
                .estado(pedido.getEstado())
                .prioridad(pedido.getPrioridad())
                .direccionEntrega(pedido.getDireccionEntrega())
                .fechaEntregaEstimada(pedido.getFechaEntregaEstimada())
                .fechaEntregaReal(pedido.getFechaEntregaReal())
                .observaciones(pedido.getObservaciones())
                .fechaCreacion(pedido.getFechaCreacion())
                .fechaActualizacion(pedido.getFechaActualizacion())
                .build();
    }

    /**
     * Convierte una lista de pedidos a lista de PedidoResponseDTO
     */
    public List<PedidoResponseDTO> toResponseDTOList(List<Pedido> pedidos) {
        if (pedidos == null) {
            return null;
        }

        return pedidos.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Actualiza una entidad Pedido con datos de PedidoCreateDTO
     */
    public void updateEntity(Pedido pedido, PedidoCreateDTO dto, Cliente cliente) {
        if (pedido == null || dto == null) {
            return;
        }

        pedido.setNumeroPedido(dto.getNumeroPedido());
        if (cliente != null) {
            pedido.setCliente(cliente);
        }
        pedido.setDescripcion(dto.getDescripcion());
        pedido.setCantidad(dto.getCantidad());
        pedido.setPrecioUnitario(dto.getPrecioUnitario());
        pedido.setDireccionEntrega(dto.getDireccionEntrega());
        pedido.setFechaEntregaEstimada(dto.getFechaEntregaEstimada());
        pedido.setObservaciones(dto.getObservaciones());

        if (dto.getEstado() != null) {
            pedido.setEstado(dto.getEstado());
        }

        if (dto.getPrioridad() != null) {
            pedido.setPrioridad(dto.getPrioridad());
        }
    }

    /**
     * Convierte de entidad Pedido a PedidoResponseDTO simple (sin cliente completo)
     */
    public PedidoResponseDTO toSimpleResponseDTO(Pedido pedido) {
        if (pedido == null) {
            return null;
        }

        return PedidoResponseDTO.builder()
                .id(pedido.getId())
                .numeroPedido(pedido.getNumeroPedido())
                .descripcion(pedido.getDescripcion())
                .cantidad(pedido.getCantidad())
                .precioUnitario(pedido.getPrecioUnitario())
                .precioTotal(pedido.getPrecioTotal())
                .estado(pedido.getEstado())
                .prioridad(pedido.getPrioridad())
                .direccionEntrega(pedido.getDireccionEntrega())
                .fechaEntregaEstimada(pedido.getFechaEntregaEstimada())
                .fechaEntregaReal(pedido.getFechaEntregaReal())
                .observaciones(pedido.getObservaciones())
                .fechaCreacion(pedido.getFechaCreacion())
                .fechaActualizacion(pedido.getFechaActualizacion())
                .build();
    }
}