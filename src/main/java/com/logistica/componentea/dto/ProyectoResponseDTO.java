package com.logistica.componentea.dto;

import com.logistica.componentea.entity.Proyecto.EstadoProyecto;
import com.logistica.componentea.entity.Proyecto.PrioridadProyecto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO para respuestas de proyectos
 */
public class ProyectoResponseDTO {

    private Long id;
    private String nombre;
    private String codigoProyecto;
    private String descripcion;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private BigDecimal presupuestoTotal;
    private BigDecimal presupuestoGastado;
    private BigDecimal presupuestoDisponible;
    private EstadoProyecto estado;
    private PrioridadProyecto prioridad;
    private String clienteResponsable;
    private String emailResponsable;
    private String telefonoResponsable;
    private String ubicacion;
    private String observaciones;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    // Campos calculados
    private BigDecimal porcentajeAvance;
    private Boolean estaDentroDelPresupuesto;
    private Integer totalRecursos;
    private List<RecursoResponseDTO> recursos;

    // Constructores
    public ProyectoResponseDTO() {}

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCodigoProyecto() { return codigoProyecto; }
    public void setCodigoProyecto(String codigoProyecto) { this.codigoProyecto = codigoProyecto; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public BigDecimal getPresupuestoTotal() { return presupuestoTotal; }
    public void setPresupuestoTotal(BigDecimal presupuestoTotal) { this.presupuestoTotal = presupuestoTotal; }

    public BigDecimal getPresupuestoGastado() { return presupuestoGastado; }
    public void setPresupuestoGastado(BigDecimal presupuestoGastado) { this.presupuestoGastado = presupuestoGastado; }

    public BigDecimal getPresupuestoDisponible() { return presupuestoDisponible; }
    public void setPresupuestoDisponible(BigDecimal presupuestoDisponible) { this.presupuestoDisponible = presupuestoDisponible; }

    public EstadoProyecto getEstado() { return estado; }
    public void setEstado(EstadoProyecto estado) { this.estado = estado; }

    public PrioridadProyecto getPrioridad() { return prioridad; }
    public void setPrioridad(PrioridadProyecto prioridad) { this.prioridad = prioridad; }

    public String getClienteResponsable() { return clienteResponsable; }
    public void setClienteResponsable(String clienteResponsable) { this.clienteResponsable = clienteResponsable; }

    public String getEmailResponsable() { return emailResponsable; }
    public void setEmailResponsable(String emailResponsable) { this.emailResponsable = emailResponsable; }

    public String getTelefonoResponsable() { return telefonoResponsable; }
    public void setTelefonoResponsable(String telefonoResponsable) { this.telefonoResponsable = telefonoResponsable; }

    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }

    public BigDecimal getPorcentajeAvance() { return porcentajeAvance; }
    public void setPorcentajeAvance(BigDecimal porcentajeAvance) { this.porcentajeAvance = porcentajeAvance; }

    public Boolean getEstaDentroDelPresupuesto() { return estaDentroDelPresupuesto; }
    public void setEstaDentroDelPresupuesto(Boolean estaDentroDelPresupuesto) { this.estaDentroDelPresupuesto = estaDentroDelPresupuesto; }

    public Integer getTotalRecursos() { return totalRecursos; }
    public void setTotalRecursos(Integer totalRecursos) { this.totalRecursos = totalRecursos; }

    public List<RecursoResponseDTO> getRecursos() { return recursos; }
    public void setRecursos(List<RecursoResponseDTO> recursos) { this.recursos = recursos; }
}
