package com.logistica.componentea.dto;

import com.logistica.componentea.entity.Pedido;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para crear un nuevo pedido
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Datos para crear un nuevo pedido")
public class PedidoCreateDTO {

    @NotBlank(message = "El número de pedido es obligatorio")
    @Size(max = 50, message = "El número de pedido no debe exceder 50 caracteres")
    @Schema(description = "Número único del pedido", example = "PED-2024-001", required = true)
    private String numeroPedido;

    @NotNull(message = "El ID del cliente es obligatorio")
    @Schema(description = "ID del cliente que realiza el pedido", example = "1", required = true)
    private Long clienteId;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 500, message = "La descripción no debe exceder 500 caracteres")
    @Schema(description = "Descripción del pedido", example = "Envío de productos electrónicos", required = true)
    private String descripcion;

    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser positiva")
    @Schema(description = "Cantidad de productos", example = "10", required = true)
    private Integer cantidad;

    @NotNull(message = "El precio unitario es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio unitario debe ser mayor a 0")
    @Digits(integer = 10, fraction = 2, message = "El precio unitario debe tener máximo 10 enteros y 2 decimales")
    @Schema(description = "Precio unitario del producto", example = "25.50", required = true)
    private BigDecimal precioUnitario;

    @Schema(description = "Estado del pedido", example = "PENDIENTE")
    private Pedido.EstadoPedido estado;

    @Schema(description = "Prioridad del pedido", example = "MEDIA")
    private Pedido.PrioridadPedido prioridad;

    @NotBlank(message = "La dirección de entrega es obligatoria")
    @Size(max = 255, message = "La dirección de entrega no debe exceder 255 caracteres")
    @Schema(description = "Dirección donde entregar el pedido", example = "Av. Libertador 123, Piso 4", required = true)
    private String direccionEntrega;

    @Schema(description = "Fecha estimada de entrega")
    private LocalDateTime fechaEntregaEstimada;

    @Size(max = 1000, message = "Las observaciones no deben exceder 1000 caracteres")
    @Schema(description = "Observaciones adicionales del pedido", example = "Entregar en horario de oficina")
    private String observaciones;
}