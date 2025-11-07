package com.logistica.componentea.dto;

import com.logistica.componentea.entity.Cliente;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para crear un nuevo cliente
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Datos para crear un nuevo cliente")
public class ClienteCreateDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    @Schema(description = "Nombre del cliente", example = "Juan", required = true)
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(min = 2, max = 100, message = "El apellido debe tener entre 2 y 100 caracteres")
    @Schema(description = "Apellido del cliente", example = "Pérez", required = true)
    private String apellido;

    @Email(message = "El email debe tener un formato válido")
    @NotBlank(message = "El email es obligatorio")
    @Schema(description = "Email del cliente", example = "juan.perez@email.com", required = true)
    private String email;

    @Pattern(regexp = "^[+]?[0-9]{8,15}$", message = "El teléfono debe tener un formato válido")
    @Schema(description = "Número de teléfono", example = "+1234567890")
    private String telefono;

    @NotBlank(message = "La dirección es obligatoria")
    @Size(max = 255, message = "La dirección no debe exceder 255 caracteres")
    @Schema(description = "Dirección del cliente", example = "Calle Principal 123", required = true)
    private String direccion;

    @Size(max = 100, message = "La ciudad no debe exceder 100 caracteres")
    @Schema(description = "Ciudad del cliente", example = "Madrid")
    private String ciudad;

    @Size(max = 100, message = "El país no debe exceder 100 caracteres")
    @Schema(description = "País del cliente", example = "España")
    private String pais;

    @Pattern(regexp = "^[0-9]{5,10}$", message = "El código postal debe tener entre 5 y 10 dígitos")
    @Schema(description = "Código postal", example = "28001")
    private String codigoPostal;

    @Schema(description = "Estado del cliente", example = "ACTIVO")
    private Cliente.EstadoCliente estado;
}