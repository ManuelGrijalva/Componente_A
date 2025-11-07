package com.logistica.componentea.dto;

import com.logistica.componentea.entity.Cliente;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para respuesta de cliente
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Datos de respuesta del cliente")
public class ClienteResponseDTO {

    @Schema(description = "ID único del cliente", example = "1")
    private Long id;

    @Schema(description = "Nombre del cliente", example = "Juan")
    private String nombre;

    @Schema(description = "Apellido del cliente", example = "Pérez")
    private String apellido;

    @Schema(description = "Email del cliente", example = "juan.perez@email.com")
    private String email;

    @Schema(description = "Número de teléfono", example = "+1234567890")
    private String telefono;

    @Schema(description = "Dirección del cliente", example = "Calle Principal 123")
    private String direccion;

    @Schema(description = "Ciudad del cliente", example = "Madrid")
    private String ciudad;

    @Schema(description = "País del cliente", example = "España")
    private String pais;

    @Schema(description = "Código postal", example = "28001")
    private String codigoPostal;

    @Schema(description = "Estado del cliente", example = "ACTIVO")
    private Cliente.EstadoCliente estado;

    @Schema(description = "Fecha de creación del cliente")
    private LocalDateTime fechaCreacion;

    @Schema(description = "Fecha de última actualización")
    private LocalDateTime fechaActualizacion;

    @Schema(description = "Número total de pedidos del cliente", example = "5")
    private Integer totalPedidos;
}