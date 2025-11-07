package com.logistica.componentea.exception;

/**
 * Excepción lanzada cuando se intenta realizar una operación de negocio inválida
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }

    public static BusinessException clienteInactivo(Long clienteId) {
        return new BusinessException("No se puede crear pedidos para el cliente inactivo con ID: " + clienteId);
    }

    public static BusinessException pedidoNoModificable(String numeroPedido) {
        return new BusinessException("El pedido " + numeroPedido + " no puede ser modificado en su estado actual");
    }

    public static BusinessException cambioEstadoInvalido(String estadoActual, String estadoNuevo) {
        return new BusinessException("No se puede cambiar el estado de " + estadoActual + " a " + estadoNuevo);
    }

    public static BusinessException datosInconsistentes(String mensaje) {
        return new BusinessException("Datos inconsistentes: " + mensaje);
    }
}
