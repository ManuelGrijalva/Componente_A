package com.logistica.componentea.exception;

import com.logistica.componentec.dto.ErrorResponseDTO;
import com.logistica.componentec.exception.ConflictoNegocioException;
import com.logistica.componentec.exception.LogisticaException;
import com.logistica.componentec.exception.RecursoNoEncontradoException;
import com.logistica.componentec.exception.SolicitudInvalidaException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Manejador global de excepciones empresariales para la aplicación
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Maneja excepciones específicas de logística
     */
    @ExceptionHandler(LogisticaException.class)
    public ResponseEntity<ErrorResponseDTO> handleLogisticaException(
            LogisticaException ex, WebRequest request) {

        log.warn("Excepción de logística: {} - {}", ex.getCodigo(), ex.getMessage());

        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                ex.getCodigo(),
                ex.getMessage(),
                request.getDescription(false).replace("uri=", ""),
                ex.getHttpStatus()
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.valueOf(ex.getHttpStatus()));
    }

    /**
     * Maneja excepciones de recurso no encontrado
     */
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorResponseDTO> handleRecursoNoEncontradoException(
            RecursoNoEncontradoException ex, WebRequest request) {

        log.warn("Recurso no encontrado: {}", ex.getMessage());

        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                ex.getCodigo(),
                ex.getMessage(),
                request.getDescription(false).replace("uri=", ""),
                ex.getHttpStatus()
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Maneja excepciones de solicitud inválida
     */
    @ExceptionHandler(SolicitudInvalidaException.class)
    public ResponseEntity<ErrorResponseDTO> handleSolicitudInvalidaException(
            SolicitudInvalidaException ex, WebRequest request) {

        log.warn("Solicitud inválida: {}", ex.getMessage());

        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                ex.getCodigo(),
                ex.getMessage(),
                request.getDescription(false).replace("uri=", ""),
                ex.getHttpStatus()
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Maneja excepciones de conflicto de negocio
     */
    @ExceptionHandler(ConflictoNegocioException.class)
    public ResponseEntity<ErrorResponseDTO> handleConflictoNegocioException(
            ConflictoNegocioException ex, WebRequest request) {

        log.warn("Conflicto de negocio: {}", ex.getMessage());

        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                ex.getCodigo(),
                ex.getMessage(),
                request.getDescription(false).replace("uri=", ""),
                ex.getHttpStatus()
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }



    /**
     * Maneja errores de validación de parámetros de métodos
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidationExceptions(
            MethodArgumentNotValidException ex, WebRequest request) {
        
        log.warn("Error de validación: {}", ex.getMessage());

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        String mensaje = "Errores de validación: " + errors.toString();
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                "VALIDATION_ERROR",
                mensaje,
                request.getDescription(false).replace("uri=", ""),
                400
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Maneja errores de violación de restricciones
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponseDTO> handleConstraintViolationException(
            ConstraintViolationException ex, WebRequest request) {

        log.warn("Error de restricciones: {}", ex.getMessage());

        Map<String, String> errors = new HashMap<>();
        Set<ConstraintViolation<?>> violations = ex.getConstraintViolations();
        for (ConstraintViolation<?> violation : violations) {
            String fieldName = violation.getPropertyPath().toString();
            String errorMessage = violation.getMessage();
            errors.put(fieldName, errorMessage);
        }

        String mensaje = "Violación de restricciones: " + errors.toString();
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                "CONSTRAINT_VIOLATION",
                mensaje,
                request.getDescription(false).replace("uri=", ""),
                400
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Maneja errores de integridad de datos
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponseDTO> handleDataIntegrityViolationException(
            DataIntegrityViolationException ex, WebRequest request) {

        log.error("Error de integridad de datos: {}", ex.getMessage());

        String message = "Error de integridad de datos. Verifique que los datos no violen restricciones de base de datos.";

        // Personalizar mensaje para errores comunes
        if (ex.getMessage().contains("Duplicate entry") || ex.getMessage().contains("duplicate key")) {
            message = "Ya existe un registro con estos datos únicos.";
        } else if (ex.getMessage().contains("foreign key constraint") || ex.getMessage().contains("violates foreign key")) {
            message = "No se puede completar la operación debido a referencias en otros registros.";
        }

        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                "DATA_INTEGRITY_ERROR",
                message,
                request.getDescription(false).replace("uri=", ""),
                409
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    /**
     * Maneja errores de tipo de argumento incorrecto
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDTO> handleMethodArgumentTypeMismatchException(
            MethodArgumentTypeMismatchException ex, WebRequest request) {

        log.warn("Error de tipo de argumento: {}", ex.getMessage());

        String message = String.format("El parámetro '%s' debe ser de tipo %s",
                ex.getName(), ex.getRequiredType().getSimpleName());

        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                "ARGUMENT_TYPE_MISMATCH",
                message,
                request.getDescription(false).replace("uri=", ""),
                400
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Maneja errores de formato JSON
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDTO> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException ex, WebRequest request) {

        log.warn("Error de formato JSON: {}", ex.getMessage());

        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                "JSON_FORMAT_ERROR",
                "El cuerpo de la petición contiene JSON mal formado",
                request.getDescription(false).replace("uri=", ""),
                400
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Maneja excepciones generales no controladas
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleGenericException(
            Exception ex, WebRequest request) {
        
        log.error("Error interno del servidor: ", ex);
        
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                "INTERNAL_SERVER_ERROR",
                "Ha ocurrido un error inesperado. Por favor, contacte al administrador del sistema.",
                request.getDescription(false).replace("uri=", ""),
                500
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

