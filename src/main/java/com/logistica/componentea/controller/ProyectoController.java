package com.logistica.componentea.controller;

import com.logistica.componentea.dto.ProyectoCreateDTO;
import com.logistica.componentea.dto.ProyectoResponseDTO;
import com.logistica.componentea.entity.Proyecto.EstadoProyecto;
import com.logistica.componentea.entity.Proyecto.PrioridadProyecto;
import com.logistica.componentea.service.ProyectoService;
import com.logistica.componentec.dto.RespuestaExitosaDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controlador REST para gestión de proyectos empresariales
 */
@RestController
@RequestMapping("/api/proyectos")
@Tag(name = "Proyectos", description = "Gestión de proyectos empresariales")
@CrossOrigin(origins = "*")
public class ProyectoController {

    private final ProyectoService proyectoService;

    public ProyectoController(ProyectoService proyectoService) {
        this.proyectoService = proyectoService;
    }

    @Operation(summary = "Crear nuevo proyecto", description = "Crea un nuevo proyecto empresarial")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Proyecto creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "409", description = "Código de proyecto ya existe")
    })
    @PostMapping
    public ResponseEntity<RespuestaExitosaDTO<ProyectoResponseDTO>> crearProyecto(
            @Valid @RequestBody ProyectoCreateDTO dto) {

        ProyectoResponseDTO proyecto = proyectoService.crearProyecto(dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(RespuestaExitosaDTO.exito(proyecto, "Proyecto creado exitosamente"));
    }

    @Operation(summary = "Obtener proyecto por ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Proyecto encontrado"),
        @ApiResponse(responseCode = "404", description = "Proyecto no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<RespuestaExitosaDTO<ProyectoResponseDTO>> obtenerProyecto(
            @Parameter(description = "ID del proyecto") @PathVariable Long id) {

        ProyectoResponseDTO proyecto = proyectoService.obtenerProyectoPorId(id);

        return ResponseEntity.ok(RespuestaExitosaDTO.exito(proyecto));
    }

    @Operation(summary = "Obtener proyecto por código")
    @GetMapping("/codigo/{codigo}")
    public ResponseEntity<RespuestaExitosaDTO<ProyectoResponseDTO>> obtenerProyectoPorCodigo(
            @Parameter(description = "Código del proyecto") @PathVariable String codigo) {

        ProyectoResponseDTO proyecto = proyectoService.obtenerProyectoPorCodigo(codigo);

        return ResponseEntity.ok(RespuestaExitosaDTO.exito(proyecto));
    }

    @Operation(summary = "Actualizar proyecto")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Proyecto actualizado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Proyecto no encontrado"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    @PutMapping("/{id}")
    public ResponseEntity<RespuestaExitosaDTO<ProyectoResponseDTO>> actualizarProyecto(
            @Parameter(description = "ID del proyecto") @PathVariable Long id,
            @Valid @RequestBody ProyectoCreateDTO dto) {

        ProyectoResponseDTO proyecto = proyectoService.actualizarProyecto(id, dto);

        return ResponseEntity.ok(RespuestaExitosaDTO.exito(proyecto, "Proyecto actualizado exitosamente"));
    }

    @Operation(summary = "Eliminar proyecto")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Proyecto eliminado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Proyecto no encontrado"),
        @ApiResponse(responseCode = "409", description = "Proyecto tiene recursos asignados")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<RespuestaExitosaDTO<Void>> eliminarProyecto(
            @Parameter(description = "ID del proyecto") @PathVariable Long id) {

        proyectoService.eliminarProyecto(id);

        return ResponseEntity.ok(RespuestaExitosaDTO.exitoSinDatos("Proyecto eliminado exitosamente"));
    }

    @Operation(summary = "Listar proyectos con paginación")
    @GetMapping
    public ResponseEntity<RespuestaExitosaDTO<Page<ProyectoResponseDTO>>> listarProyectos(
            @Parameter(description = "Número de página (0-indexed)") @RequestParam(defaultValue = "0") int pagina,
            @Parameter(description = "Tamaño de página") @RequestParam(defaultValue = "10") int tamaño,
            @Parameter(description = "Campo para ordenar") @RequestParam(defaultValue = "fechaCreacion") String ordenarPor,
            @Parameter(description = "Dirección de orden (asc/desc)") @RequestParam(defaultValue = "desc") String direccion) {

        Page<ProyectoResponseDTO> proyectos = proyectoService.listarProyectos(pagina, tamaño, ordenarPor, direccion);

        return ResponseEntity.ok(RespuestaExitosaDTO.exito(proyectos));
    }

    @Operation(summary = "Buscar proyectos por criterios")
    @GetMapping("/buscar")
    public ResponseEntity<RespuestaExitosaDTO<Page<ProyectoResponseDTO>>> buscarProyectos(
            @Parameter(description = "Nombre del proyecto") @RequestParam(required = false) String nombre,
            @Parameter(description = "Estado del proyecto") @RequestParam(required = false) EstadoProyecto estado,
            @Parameter(description = "Prioridad del proyecto") @RequestParam(required = false) PrioridadProyecto prioridad,
            @Parameter(description = "Cliente responsable") @RequestParam(required = false) String clienteResponsable,
            @Parameter(description = "Número de página") @RequestParam(defaultValue = "0") int pagina,
            @Parameter(description = "Tamaño de página") @RequestParam(defaultValue = "10") int tamaño) {

        Page<ProyectoResponseDTO> proyectos = proyectoService.buscarProyectos(
            nombre, estado, prioridad, clienteResponsable, pagina, tamaño);

        return ResponseEntity.ok(RespuestaExitosaDTO.exito(proyectos));
    }

    @Operation(summary = "Obtener proyectos activos")
    @GetMapping("/activos")
    public ResponseEntity<RespuestaExitosaDTO<List<ProyectoResponseDTO>>> obtenerProyectosActivos() {
        List<ProyectoResponseDTO> proyectos = proyectoService.obtenerProyectosActivos();

        return ResponseEntity.ok(RespuestaExitosaDTO.exito(proyectos));
    }

    @Operation(summary = "Obtener proyectos por estado")
    @GetMapping("/estado/{estado}")
    public ResponseEntity<RespuestaExitosaDTO<List<ProyectoResponseDTO>>> obtenerProyectosPorEstado(
            @Parameter(description = "Estado del proyecto") @PathVariable EstadoProyecto estado) {

        List<ProyectoResponseDTO> proyectos = proyectoService.obtenerProyectosPorEstado(estado);

        return ResponseEntity.ok(RespuestaExitosaDTO.exito(proyectos));
    }

    @Operation(summary = "Cambiar estado de proyecto")
    @PatchMapping("/{id}/estado")
    public ResponseEntity<RespuestaExitosaDTO<ProyectoResponseDTO>> cambiarEstado(
            @Parameter(description = "ID del proyecto") @PathVariable Long id,
            @Parameter(description = "Nuevo estado") @RequestParam EstadoProyecto estado) {

        ProyectoResponseDTO proyecto = proyectoService.cambiarEstado(id, estado);

        return ResponseEntity.ok(RespuestaExitosaDTO.exito(proyecto, "Estado actualizado exitosamente"));
    }

    @Operation(summary = "Obtener estadísticas de proyectos")
    @GetMapping("/estadisticas")
    public ResponseEntity<RespuestaExitosaDTO<Map<String, Object>>> obtenerEstadisticas() {
        Map<String, Object> estadisticas = proyectoService.obtenerEstadisticas();

        return ResponseEntity.ok(RespuestaExitosaDTO.exito(estadisticas));
    }

    @Operation(summary = "Notificar documento creado (para integración con Componente B)")
    @PostMapping("/{id}/notificar-documento")
    public ResponseEntity<RespuestaExitosaDTO<Void>> notificarDocumentoCreado(
            @Parameter(description = "ID del proyecto") @PathVariable Long id,
            @RequestBody Map<String, Object> notificacion) {

        // Validar que el proyecto existe
        proyectoService.obtenerProyectoPorId(id);

        // Log de la notificación (en un sistema real, podría almacenar la información)
        System.out.println("Documento creado para proyecto " + id + ": " + notificacion);

        return ResponseEntity.ok(RespuestaExitosaDTO.exitoSinDatos("Notificación recibida"));
    }
}
