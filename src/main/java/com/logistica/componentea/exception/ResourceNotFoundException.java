package com.logistica.componentea.exception;

/**
 * Excepción lanzada cuando no se encuentra un recurso
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public static ResourceNotFoundException cliente(Long id) {
        return new ResourceNotFoundException("Cliente no encontrado con ID: " + id);
    }

    public static ResourceNotFoundException clienteByEmail(String email) {
        return new ResourceNotFoundException("Cliente no encontrado con email: " + email);
    }

    public static ResourceNotFoundException pedido(Long id) {
        return new ResourceNotFoundException("Pedido no encontrado con ID: " + id);
    }

    public static ResourceNotFoundException pedidoByNumero(String numeroPedido) {
        return new ResourceNotFoundException("Pedido no encontrado con número: " + numeroPedido);
    }
}
