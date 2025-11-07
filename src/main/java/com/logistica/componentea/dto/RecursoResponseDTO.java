package com.logistica.componentea.dto;

import com.logistica.componentea.entity.Recurso.TipoRecurso;
import com.logistica.componentea.entity.Recurso.EstadoRecurso;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para respuestas de recursos
 */
public class RecursoResponseDTO {

    private Long id;
    private String nombre;
    private String descripcion;
    private TipoRecurso tipoRecurso;
    private BigDecimal costoUnitario;
    private Integer cantidad;
    private Integer cantidadUtilizada;
    private Integer cantidadDisponible;
    private BigDecimal costoTotal;
    private Long proyectoId;
    private String proyectoNombre;
    private String proyectoCodigo;
    private LocalDateTime fechaAsignacion;
    private EstadoRecurso estado;
    private String proveedor;
    private String unidadMedida;
    private String observaciones;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    // Campos calculados
    private BigDecimal porcentajeUtilizacion;
    private Boolean tieneDisponibilidad;

    // Constructores
    public RecursoResponseDTO() {}

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public TipoRecurso getTipoRecurso() { return tipoRecurso; }
    public void setTipoRecurso(TipoRecurso tipoRecurso) { this.tipoRecurso = tipoRecurso; }

    public BigDecimal getCostoUnitario() { return costoUnitario; }
    public void setCostoUnitario(BigDecimal costoUnitario) { this.costoUnitario = costoUnitario; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public Integer getCantidadUtilizada() { return cantidadUtilizada; }
    public void setCantidadUtilizada(Integer cantidadUtilizada) { this.cantidadUtilizada = cantidadUtilizada; }

    public Integer getCantidadDisponible() { return cantidadDisponible; }
    public void setCantidadDisponible(Integer cantidadDisponible) { this.cantidadDisponible = cantidadDisponible; }

    public BigDecimal getCostoTotal() { return costoTotal; }
    public void setCostoTotal(BigDecimal costoTotal) { this.costoTotal = costoTotal; }

    public Long getProyectoId() { return proyectoId; }
    public void setProyectoId(Long proyectoId) { this.proyectoId = proyectoId; }

    public String getProyectoNombre() { return proyectoNombre; }
    public void setProyectoNombre(String proyectoNombre) { this.proyectoNombre = proyectoNombre; }

    public String getProyectoCodigo() { return proyectoCodigo; }
    public void setProyectoCodigo(String proyectoCodigo) { this.proyectoCodigo = proyectoCodigo; }

    public LocalDateTime getFechaAsignacion() { return fechaAsignacion; }
    public void setFechaAsignacion(LocalDateTime fechaAsignacion) { this.fechaAsignacion = fechaAsignacion; }

    public EstadoRecurso getEstado() { return estado; }
    public void setEstado(EstadoRecurso estado) { this.estado = estado; }

    public String getProveedor() { return proveedor; }
    public void setProveedor(String proveedor) { this.proveedor = proveedor; }

    public String getUnidadMedida() { return unidadMedida; }
    public void setUnidadMedida(String unidadMedida) { this.unidadMedida = unidadMedida; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }

    public BigDecimal getPorcentajeUtilizacion() { return porcentajeUtilizacion; }
    public void setPorcentajeUtilizacion(BigDecimal porcentajeUtilizacion) { this.porcentajeUtilizacion = porcentajeUtilizacion; }

    public Boolean getTieneDisponibilidad() { return tieneDisponibilidad; }
    public void setTieneDisponibilidad(Boolean tieneDisponibilidad) { this.tieneDisponibilidad = tieneDisponibilidad; }
}
