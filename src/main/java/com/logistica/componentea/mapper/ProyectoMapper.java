package com.logistica.componentea.mapper;

import com.logistica.componentea.dto.ProyectoCreateDTO;
import com.logistica.componentea.dto.ProyectoResponseDTO;
import com.logistica.componentea.dto.RecursoResponseDTO;
import com.logistica.componentea.entity.Proyecto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper para convertir entre entidades Proyecto y DTOs
 */
@Component
public class ProyectoMapper {

    private final RecursoMapper recursoMapper;

    public ProyectoMapper(RecursoMapper recursoMapper) {
        this.recursoMapper = recursoMapper;
    }

    /**
     * Convierte DTO de creación a entidad
     */
    public Proyecto toEntity(ProyectoCreateDTO dto) {
        if (dto == null) {
            return null;
        }

        return Proyecto.builder()
                .nombre(dto.getNombre())
                .codigoProyecto(dto.getCodigoProyecto())
                .descripcion(dto.getDescripcion())
                .fechaInicio(dto.getFechaInicio())
                .fechaFin(dto.getFechaFin())
                .presupuestoTotal(dto.getPresupuestoTotal())
                .estado(dto.getEstado() != null ? dto.getEstado() : Proyecto.EstadoProyecto.PLANIFICACION)
                .prioridad(dto.getPrioridad() != null ? dto.getPrioridad() : Proyecto.PrioridadProyecto.MEDIA)
                .clienteResponsable(dto.getClienteResponsable())
                .emailResponsable(dto.getEmailResponsable())
                .telefonoResponsable(dto.getTelefonoResponsable())
                .ubicacion(dto.getUbicacion())
                .observaciones(dto.getObservaciones())
                .presupuestoGastado(BigDecimal.ZERO) // Inicializar a cero
                .presupuestoDisponible(dto.getPresupuestoTotal() != null ? dto.getPresupuestoTotal() : BigDecimal.ZERO) // Inicializar a total o cero
                .build();
    }

    /**
     * Convierte entidad a DTO de respuesta
     */
    public ProyectoResponseDTO toResponseDTO(Proyecto entity) {
        if (entity == null) {
            return null;
        }

        ProyectoResponseDTO dto = new ProyectoResponseDTO();
        dto.setId(entity.getId());
        dto.setNombre(entity.getNombre());
        dto.setCodigoProyecto(entity.getCodigoProyecto());
        dto.setDescripcion(entity.getDescripcion());
        dto.setFechaInicio(entity.getFechaInicio());
        dto.setFechaFin(entity.getFechaFin());
        dto.setPresupuestoTotal(entity.getPresupuestoTotal());
        dto.setPresupuestoGastado(entity.getPresupuestoGastado());
        dto.setPresupuestoDisponible(entity.getPresupuestoDisponible());
        dto.setEstado(entity.getEstado());
        dto.setPrioridad(entity.getPrioridad());
        dto.setClienteResponsable(entity.getClienteResponsable());
        dto.setEmailResponsable(entity.getEmailResponsable());
        dto.setTelefonoResponsable(entity.getTelefonoResponsable());
        dto.setUbicacion(entity.getUbicacion());
        dto.setObservaciones(entity.getObservaciones());
        dto.setFechaCreacion(entity.getFechaCreacion());
        dto.setFechaActualizacion(entity.getFechaActualizacion());

        // Campos calculados
        dto.setPorcentajeAvance(entity.calcularPorcentajeAvance());
        dto.setEstaDentroDelPresupuesto(entity.estaDentroDelPresupuesto());

        // Recursos si están cargados
        if (entity.getRecursos() != null) {
            List<RecursoResponseDTO> recursosDTO = entity.getRecursos().stream()
                    .map(recursoMapper::toResponseDTO)
                    .collect(Collectors.toList());
            dto.setRecursos(recursosDTO);
            dto.setTotalRecursos(recursosDTO.size());
        }

        return dto;
    }

    /**
     * Convierte entidad a DTO de respuesta sin recursos (para listas)
     */
    public ProyectoResponseDTO toResponseDTOSinRecursos(Proyecto entity) {
        if (entity == null) {
            return null;
        }

        ProyectoResponseDTO dto = toResponseDTO(entity);
        dto.setRecursos(null); // No incluir recursos en listas
        return dto;
    }

    /**
     * Actualiza entidad existente con datos del DTO
     */
    public void updateEntity(Proyecto entity, ProyectoCreateDTO dto) {
        if (entity == null || dto == null) {
            return;
        }

        entity.setNombre(dto.getNombre());
        entity.setDescripcion(dto.getDescripcion());
        entity.setFechaInicio(dto.getFechaInicio());
        entity.setFechaFin(dto.getFechaFin());
        entity.setPresupuestoTotal(dto.getPresupuestoTotal());

        if (dto.getEstado() != null) {
            entity.setEstado(dto.getEstado());
        }
        if (dto.getPrioridad() != null) {
            entity.setPrioridad(dto.getPrioridad());
        }

        entity.setClienteResponsable(dto.getClienteResponsable());
        entity.setEmailResponsable(dto.getEmailResponsable());
        entity.setTelefonoResponsable(dto.getTelefonoResponsable());
        entity.setUbicacion(dto.getUbicacion());
        entity.setObservaciones(dto.getObservaciones());
    }

    /**
     * Convierte lista de entidades a lista de DTOs
     */
    public List<ProyectoResponseDTO> toResponseDTOList(List<Proyecto> entities) {
        if (entities == null) {
            return null;
        }

        return entities.stream()
                .map(this::toResponseDTOSinRecursos)
                .collect(Collectors.toList());
    }
}
