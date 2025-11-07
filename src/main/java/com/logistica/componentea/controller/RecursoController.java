package com.logistica.componentea.controller;

import com.logistica.componentea.dto.RecursoCreateDTO;
import com.logistica.componentea.dto.RecursoResponseDTO;
import com.logistica.componentea.entity.Recurso.TipoRecurso;
import com.logistica.componentea.entity.Recurso.EstadoRecurso;
import com.logistica.componentea.service.RecursoService;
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
 * Controlador REST para gestión de recursos empresariales
 */
@RestController
@RequestMapping("/api/recursos")
@Tag(name = "Recursos", description = "Gestión de recursos empresariales")
@CrossOrigin(origins = "*")
public class RecursoController {

    private final RecursoService recursoService;

    public RecursoController(RecursoService recursoService) {
        this.recursoService = recursoService;
    }

    @Operation(summary = "Crear nuevo recurso", description = "Crea un nuevo recurso empresarial")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Recurso creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "404", description = "Proyecto no encontrado")
    })
    @PostMapping
    public ResponseEntity<RespuestaExitosaDTO<RecursoResponseDTO>> crearRecurso(
            @Valid @RequestBody RecursoCreateDTO dto) {

        RecursoResponseDTO recurso = recursoService.crearRecurso(dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(RespuestaExitosaDTO.exito(recurso, "Recurso creado exitosamente"));
    }

    @Operation(summary = "Obtener recurso por ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Recurso encontrado"),
        @ApiResponse(responseCode = "404", description = "Recurso no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<RespuestaExitosaDTO<RecursoResponseDTO>> obtenerRecurso(
            @Parameter(description = "ID del recurso") @PathVariable Long id) {

        RecursoResponseDTO recurso = recursoService.obtenerRecursoPorId(id);

        return ResponseEntity.ok(RespuestaExitosaDTO.exito(recurso));
    }

    @Operation(summary = "Actualizar recurso")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Recurso actualizado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Recurso no encontrado"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    @PutMapping("/{id}")
    public ResponseEntity<RespuestaExitosaDTO<RecursoResponseDTO>> actualizarRecurso(
            @Parameter(description = "ID del recurso") @PathVariable Long id,
            @Valid @RequestBody RecursoCreateDTO dto) {

        RecursoResponseDTO recurso = recursoService.actualizarRecurso(id, dto);

        return ResponseEntity.ok(RespuestaExitosaDTO.exito(recurso, "Recurso actualizado exitosamente"));
    }

    @Operation(summary = "Eliminar recurso")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Recurso eliminado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Recurso no encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<RespuestaExitosaDTO<Void>> eliminarRecurso(
            @Parameter(description = "ID del recurso") @PathVariable Long id) {

        recursoService.eliminarRecurso(id);

        return ResponseEntity.ok(RespuestaExitosaDTO.exitoSinDatos("Recurso eliminado exitosamente"));
    }

    @Operation(summary = "Listar recursos con paginación")
    @GetMapping
    public ResponseEntity<RespuestaExitosaDTO<Page<RecursoResponseDTO>>> listarRecursos(
            @Parameter(description = "Número de página (0-indexed)") @RequestParam(defaultValue = "0") int pagina,
            @Parameter(description = "Tamaño de página") @RequestParam(defaultValue = "10") int tamaño,
            @Parameter(description = "Campo para ordenar") @RequestParam(defaultValue = "fechaCreacion") String ordenarPor,
            @Parameter(description = "Dirección de orden (asc/desc)") @RequestParam(defaultValue = "desc") String direccion) {

        Page<RecursoResponseDTO> recursos = recursoService.listarRecursos(pagina, tamaño, ordenarPor, direccion);

        return ResponseEntity.ok(RespuestaExitosaDTO.exito(recursos));
    }

    @Operation(summary = "Obtener recursos por proyecto")
    @GetMapping("/proyecto/{proyectoId}")
    public ResponseEntity<RespuestaExitosaDTO<Page<RecursoResponseDTO>>> obtenerRecursosPorProyecto(
            @Parameter(description = "ID del proyecto") @PathVariable Long proyectoId,
            @Parameter(description = "Número de página") @RequestParam(defaultValue = "0") int pagina,
            @Parameter(description = "Tamaño de página") @RequestParam(defaultValue = "10") int tamaño) {

        Page<RecursoResponseDTO> recursos = recursoService.obtenerRecursosPorProyecto(proyectoId, pagina, tamaño);

        return ResponseEntity.ok(RespuestaExitosaDTO.exito(recursos));
    }

    @Operation(summary = "Buscar recursos por criterios")
    @GetMapping("/buscar")
    public ResponseEntity<RespuestaExitosaDTO<Page<RecursoResponseDTO>>> buscarRecursos(
            @Parameter(description = "Nombre del recurso") @RequestParam(required = false) String nombre,
            @Parameter(description = "Tipo de recurso") @RequestParam(required = false) TipoRecurso tipoRecurso,
            @Parameter(description = "Estado del recurso") @RequestParam(required = false) EstadoRecurso estado,
            @Parameter(description = "ID del proyecto") @RequestParam(required = false) Long proyectoId,
            @Parameter(description = "Proveedor") @RequestParam(required = false) String proveedor,
            @Parameter(description = "Número de página") @RequestParam(defaultValue = "0") int pagina,
            @Parameter(description = "Tamaño de página") @RequestParam(defaultValue = "10") int tamaño) {

        Page<RecursoResponseDTO> recursos = recursoService.buscarRecursos(
            nombre, tipoRecurso, estado, proyectoId, proveedor, pagina, tamaño);

        return ResponseEntity.ok(RespuestaExitosaDTO.exito(recursos));
    }

    @Operation(summary = "Obtener recursos disponibles")
    @GetMapping("/disponibles")
    public ResponseEntity<RespuestaExitosaDTO<List<RecursoResponseDTO>>> obtenerRecursosDisponibles() {
        List<RecursoResponseDTO> recursos = recursoService.obtenerRecursosDisponibles();

        return ResponseEntity.ok(RespuestaExitosaDTO.exito(recursos));
    }

    @Operation(summary = "Obtener recursos con bajo stock")
    @GetMapping("/bajo-stock")
    public ResponseEntity<RespuestaExitosaDTO<List<RecursoResponseDTO>>> obtenerRecursosConBajoStock(
            @Parameter(description = "Umbral de cantidad mínima") @RequestParam(required = false) Integer umbral) {

        List<RecursoResponseDTO> recursos = recursoService.obtenerRecursosConBajoStock(umbral);

        return ResponseEntity.ok(RespuestaExitosaDTO.exito(recursos));
    }

    @Operation(summary = "Utilizar recurso (reducir cantidad disponible)")
    @PostMapping("/{id}/utilizar")
    public ResponseEntity<RespuestaExitosaDTO<RecursoResponseDTO>> utilizarRecurso(
            @Parameter(description = "ID del recurso") @PathVariable Long id,
            @Parameter(description = "Cantidad a utilizar") @RequestParam Integer cantidad) {

        RecursoResponseDTO recurso = recursoService.utilizarRecurso(id, cantidad);

        return ResponseEntity.ok(RespuestaExitosaDTO.exito(recurso, "Recurso utilizado exitosamente"));
    }

    @Operation(summary = "Obtener estadísticas de recursos")
    @GetMapping("/estadisticas")
    public ResponseEntity<RespuestaExitosaDTO<Map<String, Object>>> obtenerEstadisticas() {
        Map<String, Object> estadisticas = recursoService.obtenerEstadisticas();

        return ResponseEntity.ok(RespuestaExitosaDTO.exito(estadisticas));
    }

    @Operation(summary = "Obtener tipos de recursos disponibles")
    @GetMapping("/tipos")
    public ResponseEntity<RespuestaExitosaDTO<TipoRecurso[]>> obtenerTiposRecursos() {
        return ResponseEntity.ok(RespuestaExitosaDTO.exito(TipoRecurso.values()));
    }

    @Operation(summary = "Obtener estados de recursos disponibles")
    @GetMapping("/estados")
    public ResponseEntity<RespuestaExitosaDTO<EstadoRecurso[]>> obtenerEstadosRecursos() {
        return ResponseEntity.ok(RespuestaExitosaDTO.exito(EstadoRecurso.values()));
    }
}
