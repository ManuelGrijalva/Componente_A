package com.logistica.componentea.controller;

import com.logistica.componentea.dto.ClienteCreateDTO;
import com.logistica.componentea.dto.ClienteResponseDTO;
import com.logistica.componentea.entity.Cliente;
import com.logistica.componentea.service.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para gestión de clientes
 */
@Slf4j
@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
@Tag(name = "Clientes", description = "API para gestión de clientes")
public class ClienteController {

    private final ClienteService clienteService;

    @Operation(summary = "Crear nuevo cliente", description = "Crea un nuevo cliente en el sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Cliente creado exitosamente",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClienteResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
        @ApiResponse(responseCode = "409", description = "Cliente ya existe con el email proporcionado")
    })
    @PostMapping
    public ResponseEntity<ClienteResponseDTO> crearCliente(
            @Valid @RequestBody ClienteCreateDTO clienteCreateDTO) {
        
        log.info("Solicitud para crear cliente con email: {}", clienteCreateDTO.getEmail());
        ClienteResponseDTO cliente = clienteService.crearCliente(clienteCreateDTO);
        return new ResponseEntity<>(cliente, HttpStatus.CREATED);
    }

    @Operation(summary = "Obtener cliente por ID", description = "Obtiene un cliente específico por su ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cliente encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClienteResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> obtenerClientePorId(
            @Parameter(description = "ID del cliente", required = true)
            @PathVariable Long id) {

        log.info("Solicitud para obtener cliente con ID: {}", id);
        ClienteResponseDTO cliente = clienteService.obtenerClientePorId(id);
        return ResponseEntity.ok(cliente);
    }

    @Operation(summary = "Obtener cliente por email", description = "Obtiene un cliente específico por su email")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cliente encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClienteResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    })
    @GetMapping("/email/{email}")
    public ResponseEntity<ClienteResponseDTO> obtenerClientePorEmail(
            @Parameter(description = "Email del cliente", required = true)
            @PathVariable String email) {

        log.info("Solicitud para obtener cliente con email: {}", email);
        ClienteResponseDTO cliente = clienteService.obtenerClientePorEmail(email);
        return ResponseEntity.ok(cliente);
    }

    @Operation(summary = "Listar todos los clientes", description = "Obtiene una lista paginada de todos los clientes")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de clientes obtenida exitosamente")
    })
    @GetMapping
    public ResponseEntity<Page<ClienteResponseDTO>> obtenerTodosLosClientes(
            @PageableDefault(size = 20) Pageable pageable) {
        
        log.info("Solicitud para obtener todos los clientes con paginación: {}", pageable);
        Page<ClienteResponseDTO> clientes = clienteService.obtenerTodosLosClientes(pageable);
        return ResponseEntity.ok(clientes);
    }

    @Operation(summary = "Buscar clientes", description = "Busca clientes por texto en nombre, apellido o email")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Búsqueda realizada exitosamente")
    })
    @GetMapping("/buscar")
    public ResponseEntity<Page<ClienteResponseDTO>> buscarClientes(
            @Parameter(description = "Texto a buscar en nombre, apellido o email", required = true)
            @RequestParam String filtro,
            @PageableDefault(size = 20) Pageable pageable) {

        log.info("Solicitud para buscar clientes con filtro: {}", filtro);
        Page<ClienteResponseDTO> clientes = clienteService.buscarClientesPorFiltro(filtro, pageable);
        return ResponseEntity.ok(clientes);
    }

    @Operation(summary = "Obtener clientes por estado", description = "Obtiene clientes filtrados por estado")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de clientes por estado obtenida exitosamente")
    })
    @GetMapping("/estado/{estado}")
    public ResponseEntity<Page<ClienteResponseDTO>> obtenerClientesPorEstado(
            @Parameter(description = "Estado del cliente", required = true)
            @PathVariable Cliente.EstadoCliente estado,
            @PageableDefault(size = 20) Pageable pageable) {
        
        log.info("Solicitud para obtener clientes con estado: {}", estado);
        Page<ClienteResponseDTO> clientes = clienteService.obtenerClientesPorEstado(estado, pageable);
        return ResponseEntity.ok(clientes);
    }

    @Operation(summary = "Obtener clientes por ciudad", description = "Obtiene clientes de una ciudad específica")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de clientes por ciudad obtenida exitosamente")
    })
    @GetMapping("/ciudad/{ciudad}")
    public ResponseEntity<List<ClienteResponseDTO>> obtenerClientesPorCiudad(
            @Parameter(description = "Ciudad del cliente", required = true)
            @PathVariable String ciudad) {

        log.info("Solicitud para obtener clientes de la ciudad: {}", ciudad);
        List<ClienteResponseDTO> clientes = clienteService.obtenerClientesPorCiudad(ciudad);
        return ResponseEntity.ok(clientes);
    }

    @Operation(summary = "Obtener clientes por país", description = "Obtiene clientes de un país específico")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de clientes por país obtenida exitosamente")
    })
    @GetMapping("/pais/{pais}")
    public ResponseEntity<List<ClienteResponseDTO>> obtenerClientesPorPais(
            @Parameter(description = "País del cliente", required = true)
            @PathVariable String pais) {

        log.info("Solicitud para obtener clientes del país: {}", pais);
        List<ClienteResponseDTO> clientes = clienteService.obtenerClientesPorPais(pais);
        return ResponseEntity.ok(clientes);
    }

    @Operation(summary = "Actualizar cliente", description = "Actualiza los datos de un cliente existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cliente actualizado exitosamente",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClienteResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado"),
        @ApiResponse(responseCode = "409", description = "Email ya está en uso por otro cliente")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> actualizarCliente(
            @Parameter(description = "ID del cliente", required = true)
            @PathVariable Long id,
            @Valid @RequestBody ClienteCreateDTO clienteCreateDTO) {
        
        log.info("Solicitud para actualizar cliente con ID: {}", id);
        ClienteResponseDTO cliente = clienteService.actualizarCliente(id, clienteCreateDTO);
        return ResponseEntity.ok(cliente);
    }

    @Operation(summary = "Cambiar estado del cliente", description = "Cambia el estado de un cliente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Estado del cliente cambiado exitosamente",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClienteResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    })
    @PatchMapping("/{id}/estado")
    public ResponseEntity<ClienteResponseDTO> cambiarEstadoCliente(
            @Parameter(description = "ID del cliente", required = true)
            @PathVariable Long id,
            @Parameter(description = "Nuevo estado del cliente", required = true)
            @RequestParam Cliente.EstadoCliente estado) {

        log.info("Solicitud para cambiar estado del cliente ID: {} a {}", id, estado);
        ClienteResponseDTO cliente = clienteService.cambiarEstadoCliente(id, estado);
        return ResponseEntity.ok(cliente);
    }

    @Operation(summary = "Eliminar cliente", description = "Marca un cliente como inactivo (soft delete)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Cliente eliminado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCliente(
            @Parameter(description = "ID del cliente", required = true)
            @PathVariable Long id) {

        log.info("Solicitud para eliminar cliente con ID: {}", id);
        clienteService.eliminarCliente(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Contar clientes por estado", description = "Obtiene el número de clientes por estado")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Conteo obtenido exitosamente")
    })
    @GetMapping("/estadisticas/estado/{estado}")
    public ResponseEntity<Long> contarClientesPorEstado(
            @Parameter(description = "Estado del cliente", required = true)
            @PathVariable Cliente.EstadoCliente estado) {

        log.info("Solicitud para contar clientes con estado: {}", estado);
        long count = clienteService.contarClientesPorEstado(estado);
        return ResponseEntity.ok(count);
    }

    @Operation(summary = "Verificar existencia de email", description = "Verifica si existe un cliente con el email dado")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Verificación realizada exitosamente")
    })
    @GetMapping("/verificar-email/{email}")
    public ResponseEntity<Boolean> verificarExistenciaEmail(
            @Parameter(description = "Email a verificar", required = true)
            @PathVariable String email) {

        log.info("Solicitud para verificar existencia del email: {}", email);
        boolean existe = clienteService.existeClientePorEmail(email);
        return ResponseEntity.ok(existe);
    }
}