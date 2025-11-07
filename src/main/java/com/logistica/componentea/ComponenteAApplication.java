package com.logistica.componentea;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.Contact;

/**
 * Clase principal de Componente A - Sistema de gestión de clientes y pedidos
 * para empresa de logística.
 * 
 * @author Manuel Grijalva
 * @version 1.0.0
 */
@SpringBootApplication
@OpenAPIDefinition(
    info = @Info(
        title = "Componente A - API de Clientes y Pedidos",
        version = "1.0.0",
        description = "Sistema de gestión de clientes y pedidos para empresa de logística",
        contact = @Contact(
            name = "Equipo de Desarrollo",
            email = "desarrollo@logistica.com"
        )
    )
)
public class ComponenteAApplication {

    public static void main(String[] args) {
        SpringApplication.run(ComponenteAApplication.class, args);
    }

}