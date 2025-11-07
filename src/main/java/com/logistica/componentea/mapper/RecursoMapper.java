package com.logistica.componentea.mapper;

import com.logistica.componentea.dto.RecursoCreateDTO;
import com.logistica.componentea.dto.RecursoResponseDTO;
import com.logistica.componentea.entity.Recurso;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper para convertir entre entidades Recurso y DTOs
 */
@Component
public class RecursoMapper {

    /**
     * Convierte DTO de creación a entidad (sin proyecto, se asigna en el servicio)
     */
    public Recurso toEntity(RecursoCreateDTO dto) {
        if (dto == null) {
            return null;
        }

        return Recurso.builder()
                .nombre(dto.getNombre())
                .descripcion(dto.getDescripcion())
                .tipoRecurso(dto.getTipoRecurso())
                .costoUnitario(dto.getCostoUnitario())
                .cantidad(dto.getCantidad())
                .fechaAsignacion(dto.getFechaAsignacion())
                .estado(dto.getEstado() != null ? dto.getEstado() : Recurso.EstadoRecurso.DISPONIBLE)
                .proveedor(dto.getProveedor())
                .unidadMedida(dto.getUnidadMedida())
                .observaciones(dto.getObservaciones())
                .build();
    }

    /**
     * Convierte entidad a DTO de respuesta
     */
    public RecursoResponseDTO toResponseDTO(Recurso entity) {
        if (entity == null) {
            return null;
        }

        RecursoResponseDTO dto = new RecursoResponseDTO();
        dto.setId(entity.getId());
        dto.setNombre(entity.getNombre());
        dto.setDescripcion(entity.getDescripcion());
        dto.setTipoRecurso(entity.getTipoRecurso());
        dto.setCostoUnitario(entity.getCostoUnitario());
        dto.setCantidad(entity.getCantidad());
        dto.setCantidadUtilizada(entity.getCantidadUtilizada());
        dto.setCantidadDisponible(entity.getCantidadDisponible());
        dto.setCostoTotal(entity.getCostoTotal());
        dto.setFechaAsignacion(entity.getFechaAsignacion());
        dto.setEstado(entity.getEstado());
        dto.setProveedor(entity.getProveedor());
        dto.setUnidadMedida(entity.getUnidadMedida());
        dto.setObservaciones(entity.getObservaciones());
        dto.setFechaCreacion(entity.getFechaCreacion());
        dto.setFechaActualizacion(entity.getFechaActualizacion());

        // Información del proyecto
        if (entity.getProyecto() != null) {
            dto.setProyectoId(entity.getProyecto().getId());
            dto.setProyectoNombre(entity.getProyecto().getNombre());
            dto.setProyectoCodigo(entity.getProyecto().getCodigoProyecto());
        }

        // Campos calculados
        dto.setPorcentajeUtilizacion(entity.calcularPorcentajeUtilizacion());
        dto.setTieneDisponibilidad(entity.tieneDisponibilidad());

        return dto;
    }

    /**
     * Actualiza entidad existente con datos del DTO
     */
    public void updateEntity(Recurso entity, RecursoCreateDTO dto) {
        if (entity == null || dto == null) {
            return;
        }

        entity.setNombre(dto.getNombre());
        entity.setDescripcion(dto.getDescripcion());
        entity.setTipoRecurso(dto.getTipoRecurso());
        entity.setCostoUnitario(dto.getCostoUnitario());
        entity.setCantidad(dto.getCantidad());
        entity.setFechaAsignacion(dto.getFechaAsignacion());

        if (dto.getEstado() != null) {
            entity.setEstado(dto.getEstado());
        }

        entity.setProveedor(dto.getProveedor());
        entity.setUnidadMedida(dto.getUnidadMedida());
        entity.setObservaciones(dto.getObservaciones());
    }

    /**
     * Convierte lista de entidades a lista de DTOs
     */
    public List<RecursoResponseDTO> toResponseDTOList(List<Recurso> entities) {
        if (entities == null) {
            return null;
        }

        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
}
