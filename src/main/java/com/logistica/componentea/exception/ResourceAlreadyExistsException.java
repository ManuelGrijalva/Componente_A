package com.logistica.componentea.exception;

/**
 * Excepción lanzada cuando se intenta crear un recurso que ya existe
 */
public class ResourceAlreadyExistsException extends RuntimeException {

    public ResourceAlreadyExistsException(String message) {
        super(message);
    }

    public ResourceAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }

    public static ResourceAlreadyExistsException clienteEmail(String email) {
        return new ResourceAlreadyExistsException("Ya existe un cliente con el email: " + email);
    }

    public static ResourceAlreadyExistsException pedidoNumero(String numeroPedido) {
        return new ResourceAlreadyExistsException("Ya existe un pedido con el número: " + numeroPedido);
    }
}
