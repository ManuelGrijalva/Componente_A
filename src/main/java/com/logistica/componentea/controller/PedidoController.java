package com.logistica.componentea.controller;

import com.logistica.componentea.dto.PedidoCreateDTO;
import com.logistica.componentea.dto.PedidoResponseDTO;
import com.logistica.componentea.entity.Pedido;
import com.logistica.componentea.service.PedidoService;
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
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador REST para gestión de pedidos
 */
@Slf4j
@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
@Tag(name = "Pedidos", description = "API para gestión de pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    @Operation(summary = "Crear nuevo pedido", description = "Crea un nuevo pedido en el sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Pedido creado exitosamente",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = PedidoResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o cliente inactivo"),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado"),
        @ApiResponse(responseCode = "409", description = "Número de pedido ya existe")
    })
    @PostMapping
    public ResponseEntity<PedidoResponseDTO> crearPedido(
            @Valid @RequestBody PedidoCreateDTO pedidoCreateDTO) {
        
        log.info("Solicitud para crear pedido número: {}", pedidoCreateDTO.getNumeroPedido());
        PedidoResponseDTO pedido = pedidoService.crearPedido(pedidoCreateDTO);
        return new ResponseEntity<>(pedido, HttpStatus.CREATED);
    }

    @Operation(summary = "Obtener pedido por ID", description = "Obtiene un pedido específico por su ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Pedido encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = PedidoResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Pedido no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponseDTO> obtenerPedidoPorId(
            @Parameter(description = "ID del pedido", required = true)
            @PathVariable Long id) {

        log.info("Solicitud para obtener pedido con ID: {}", id);
        PedidoResponseDTO pedido = pedidoService.obtenerPedidoPorId(id);
        return ResponseEntity.ok(pedido);
    }

    @Operation(summary = "Obtener pedido por número", description = "Obtiene un pedido específico por su número")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Pedido encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = PedidoResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Pedido no encontrado")
    })
    @GetMapping("/numero/{numeroPedido}")
    public ResponseEntity<PedidoResponseDTO> obtenerPedidoPorNumero(
            @Parameter(description = "Número del pedido", required = true)
            @PathVariable String numeroPedido) {

        log.info("Solicitud para obtener pedido con número: {}", numeroPedido);
        PedidoResponseDTO pedido = pedidoService.obtenerPedidoPorNumero(numeroPedido);
        return ResponseEntity.ok(pedido);
    }

    @Operation(summary = "Listar todos los pedidos", description = "Obtiene una lista paginada de todos los pedidos")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de pedidos obtenida exitosamente")
    })
    @GetMapping
    public ResponseEntity<Page<PedidoResponseDTO>> obtenerTodosLosPedidos(
            @PageableDefault(size = 20) Pageable pageable) {

        log.info("Solicitud para obtener todos los pedidos con paginación: {}", pageable);
        Page<PedidoResponseDTO> pedidos = pedidoService.obtenerTodosLosPedidos(pageable);
        return ResponseEntity.ok(pedidos);
    }

    @Operation(summary = "Buscar pedidos", description = "Busca pedidos por texto en número, descripción o cliente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Búsqueda realizada exitosamente")
    })
    @GetMapping("/buscar")
    public ResponseEntity<Page<PedidoResponseDTO>> buscarPedidos(
            @Parameter(description = "Texto a buscar", required = true)
            @RequestParam String filtro,
            @PageableDefault(size = 20) Pageable pageable) {

        log.info("Solicitud para buscar pedidos con filtro: {}", filtro);
        Page<PedidoResponseDTO> pedidos = pedidoService.buscarPedidosPorFiltro(filtro, pageable);
        return ResponseEntity.ok(pedidos);
    }

    @Operation(summary = "Obtener pedidos por cliente", description = "Obtiene pedidos de un cliente específico")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de pedidos por cliente obtenida exitosamente"),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    })
    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<Page<PedidoResponseDTO>> obtenerPedidosPorCliente(
            @Parameter(description = "ID del cliente", required = true)
            @PathVariable Long clienteId,
            @PageableDefault(size = 20) Pageable pageable) {
        
        log.info("Solicitud para obtener pedidos del cliente ID: {}", clienteId);
        Page<PedidoResponseDTO> pedidos = pedidoService.obtenerPedidosPorCliente(clienteId, pageable);
        return ResponseEntity.ok(pedidos);
    }

    @Operation(summary = "Obtener pedidos por estado", description = "Obtiene pedidos filtrados por estado")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de pedidos por estado obtenida exitosamente")
    })
    @GetMapping("/estado/{estado}")
    public ResponseEntity<Page<PedidoResponseDTO>> obtenerPedidosPorEstado(
            @Parameter(description = "Estado del pedido", required = true)
            @PathVariable Pedido.EstadoPedido estado,
            @PageableDefault(size = 20) Pageable pageable) {
        
        log.info("Solicitud para obtener pedidos con estado: {}", estado);
        Page<PedidoResponseDTO> pedidos = pedidoService.obtenerPedidosPorEstado(estado, pageable);
        return ResponseEntity.ok(pedidos);
    }

    @Operation(summary = "Obtener pedidos por prioridad", description = "Obtiene pedidos de una prioridad específica")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de pedidos por prioridad obtenida exitosamente")
    })
    @GetMapping("/prioridad/{prioridad}")
    public ResponseEntity<List<PedidoResponseDTO>> obtenerPedidosPorPrioridad(
            @Parameter(description = "Prioridad del pedido", required = true)
            @PathVariable Pedido.PrioridadPedido prioridad) {

        log.info("Solicitud para obtener pedidos con prioridad: {}", prioridad);
        List<PedidoResponseDTO> pedidos = pedidoService.obtenerPedidosPorPrioridad(prioridad);
        return ResponseEntity.ok(pedidos);
    }

    @Operation(summary = "Obtener pedidos por rango de fechas", description = "Obtiene pedidos creados en un rango de fechas")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de pedidos por fechas obtenida exitosamente")
    })
    @GetMapping("/fechas")
    public ResponseEntity<List<PedidoResponseDTO>> obtenerPedidosPorRangoFechas(
            @Parameter(description = "Fecha de inicio", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @Parameter(description = "Fecha de fin", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin) {

        log.info("Solicitud para obtener pedidos entre {} y {}", fechaInicio, fechaFin);
        List<PedidoResponseDTO> pedidos = pedidoService.obtenerPedidosPorRangoFechas(fechaInicio, fechaFin);
        return ResponseEntity.ok(pedidos);
    }

    @Operation(summary = "Obtener pedidos por rango de precios", description = "Obtiene pedidos en un rango de precios")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de pedidos por precios obtenida exitosamente")
    })
    @GetMapping("/precios")
    public ResponseEntity<List<PedidoResponseDTO>> obtenerPedidosPorRangoPrecios(
            @Parameter(description = "Monto mínimo", required = true)
            @RequestParam BigDecimal montoMinimo,
            @Parameter(description = "Monto máximo", required = true)
            @RequestParam BigDecimal montoMaximo) {

        log.info("Solicitud para obtener pedidos entre {} y {}", montoMinimo, montoMaximo);
        List<PedidoResponseDTO> pedidos = pedidoService.obtenerPedidosPorRangoPrecios(montoMinimo, montoMaximo);
        return ResponseEntity.ok(pedidos);
    }

    @Operation(summary = "Actualizar pedido", description = "Actualiza los datos de un pedido existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Pedido actualizado exitosamente",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = PedidoResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o pedido no modificable"),
        @ApiResponse(responseCode = "404", description = "Pedido no encontrado"),
        @ApiResponse(responseCode = "409", description = "Número de pedido ya está en uso")
    })
    @PutMapping("/{id}")
    public ResponseEntity<PedidoResponseDTO> actualizarPedido(
            @Parameter(description = "ID del pedido", required = true)
            @PathVariable Long id,
            @Valid @RequestBody PedidoCreateDTO pedidoCreateDTO) {
        
        log.info("Solicitud para actualizar pedido con ID: {}", id);
        PedidoResponseDTO pedido = pedidoService.actualizarPedido(id, pedidoCreateDTO);
        return ResponseEntity.ok(pedido);
    }

    @Operation(summary = "Cambiar estado del pedido", description = "Cambia el estado de un pedido")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Estado del pedido cambiado exitosamente",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = PedidoResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Transición de estado inválida"),
        @ApiResponse(responseCode = "404", description = "Pedido no encontrado")
    })
    @PatchMapping("/{id}/estado")
    public ResponseEntity<PedidoResponseDTO> cambiarEstadoPedido(
            @Parameter(description = "ID del pedido", required = true)
            @PathVariable Long id,
            @Parameter(description = "Nuevo estado del pedido", required = true)
            @RequestParam Pedido.EstadoPedido estado) {

        log.info("Solicitud para cambiar estado del pedido ID: {} a {}", id, estado);
        PedidoResponseDTO pedido = pedidoService.cambiarEstadoPedido(id, estado);
        return ResponseEntity.ok(pedido);
    }

    @Operation(summary = "Cancelar pedido", description = "Cancela un pedido existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Pedido cancelado exitosamente",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = PedidoResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "No se puede cancelar el pedido en su estado actual"),
        @ApiResponse(responseCode = "404", description = "Pedido no encontrado")
    })
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<PedidoResponseDTO> cancelarPedido(
            @Parameter(description = "ID del pedido", required = true)
            @PathVariable Long id) {

        log.info("Solicitud para cancelar pedido con ID: {}", id);
        PedidoResponseDTO pedido = pedidoService.cancelarPedido(id);
        return ResponseEntity.ok(pedido);
    }

    @Operation(summary = "Obtener pedidos vencidos", description = "Obtiene todos los pedidos vencidos")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de pedidos vencidos obtenida exitosamente")
    })
    @GetMapping("/vencidos")
    public ResponseEntity<List<PedidoResponseDTO>> obtenerPedidosVencidos() {

        log.info("Solicitud para obtener pedidos vencidos");
        List<PedidoResponseDTO> pedidos = pedidoService.obtenerPedidosVencidos();
        return ResponseEntity.ok(pedidos);
    }

    @Operation(summary = "Obtener estadísticas de pedidos",
               description = "Obtiene estadísticas generales de pedidos para integración con otros componentes")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Estadísticas obtenidas exitosamente")
    })
    @GetMapping("/estadisticas")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticasPedidos() {
        log.info("Solicitud para obtener estadísticas generales de pedidos");

        Map<String, Object> estadisticas = new HashMap<>();
        estadisticas.put("totalPedidos", pedidoService.contarTotalPedidos());
        estadisticas.put("totalMontoVentas", pedidoService.obtenerTotalVentas());
        estadisticas.put("pedidosPendientes", pedidoService.contarPedidosPorEstado(Pedido.EstadoPedido.PENDIENTE));

        return ResponseEntity.ok(estadisticas);
    }

    @Operation(summary = "Contar pedidos por estado", description = "Obtiene el número de pedidos por estado")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Conteo obtenido exitosamente")
    })
    @GetMapping("/estadisticas/estado/{estado}")
    public ResponseEntity<Long> contarPedidosPorEstado(
            @Parameter(description = "Estado del pedido", required = true)
            @PathVariable Pedido.EstadoPedido estado) {

        log.info("Solicitud para contar pedidos con estado: {}", estado);
        long count = pedidoService.contarPedidosPorEstado(estado);
        return ResponseEntity.ok(count);
    }

    @Operation(summary = "Obtener total de ventas", description = "Obtiene el total de ventas en un rango de fechas")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Total de ventas obtenido exitosamente")
    })
    @GetMapping("/estadisticas/ventas")
    public ResponseEntity<BigDecimal> obtenerTotalVentas(
            @Parameter(description = "Fecha de inicio", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @Parameter(description = "Fecha de fin", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin) {
        
        log.info("Solicitud para obtener total de ventas entre {} y {}", fechaInicio, fechaFin);
        BigDecimal total = pedidoService.obtenerTotalVentasPorFechas(fechaInicio, fechaFin);
        return ResponseEntity.ok(total);
    }
}