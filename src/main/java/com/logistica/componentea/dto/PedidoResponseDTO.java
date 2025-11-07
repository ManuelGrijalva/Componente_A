package com.logistica.componentea.dto;

import com.logistica.componentea.entity.Pedido;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para respuesta de pedido
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Datos de respuesta del pedido")
public class PedidoResponseDTO {

    @Schema(description = "ID único del pedido", example = "1")
    private Long id;

    @Schema(description = "Número único del pedido", example = "PED-2024-001")
    private String numeroPedido;

    @Schema(description = "Información del cliente")
    private ClienteResponseDTO cliente;

    @Schema(description = "Descripción del pedido", example = "Envío de productos electrónicos")
    private String descripcion;

    @Schema(description = "Cantidad de productos", example = "10")
    private Integer cantidad;

    @Schema(description = "Precio unitario del producto", example = "25.50")
    private BigDecimal precioUnitario;

    @Schema(description = "Precio total del pedido", example = "255.00")
    private BigDecimal precioTotal;

    @Schema(description = "Estado del pedido", example = "PENDIENTE")
    private Pedido.EstadoPedido estado;

    @Schema(description = "Prioridad del pedido", example = "MEDIA")
    private Pedido.PrioridadPedido prioridad;

    @Schema(description = "Dirección donde entregar el pedido", example = "Av. Libertador 123, Piso 4")
    private String direccionEntrega;

    @Schema(description = "Fecha estimada de entrega")
    private LocalDateTime fechaEntregaEstimada;

    @Schema(description = "Fecha real de entrega")
    private LocalDateTime fechaEntregaReal;

    @Schema(description = "Observaciones adicionales del pedido", example = "Entregar en horario de oficina")
    private String observaciones;

    @Schema(description = "Fecha de creación del pedido")
    private LocalDateTime fechaCreacion;

    @Schema(description = "Fecha de última actualización")
    private LocalDateTime fechaActualizacion;
}