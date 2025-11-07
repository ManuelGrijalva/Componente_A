package com.logistica.componentea.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Clase para respuestas de error estándar
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Respuesta de error estándar")
public class ErrorResponse {

    @Schema(description = "Timestamp del error")
    private LocalDateTime timestamp;

    @Schema(description = "Código de estado HTTP", example = "404")
    private int status;

    @Schema(description = "Tipo de error", example = "Recurso no encontrado")
    private String error;

    @Schema(description = "Mensaje descriptivo del error", example = "Cliente no encontrado con ID: 1")
    private String message;

    @Schema(description = "Ruta que causó el error", example = "/api/clientes/1")
    private String path;

    @Schema(description = "Errores específicos de validación")
    private Map<String, String> validationErrors;
}
