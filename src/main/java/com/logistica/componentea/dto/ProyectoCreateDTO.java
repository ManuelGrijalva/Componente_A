package com.logistica.componentea.dto;

import com.logistica.componentea.entity.Proyecto.EstadoProyecto;
import com.logistica.componentea.entity.Proyecto.PrioridadProyecto;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO para crear/actualizar proyectos
 */
public class ProyectoCreateDTO {

    @NotBlank(message = "El nombre del proyecto es obligatorio")
    @Size(min = 2, max = 150, message = "El nombre debe tener entre 2 y 150 caracteres")
    private String nombre;

    @NotBlank(message = "El código del proyecto es obligatorio")
    @Pattern(regexp = "^[A-Z]{2,3}-[0-9]{4,6}$", message = "El código debe tener formato PR-001234")
    private String codigoProyecto;

    @Size(max = 500, message = "La descripción no debe exceder 500 caracteres")
    private String descripcion;

    @NotNull(message = "La fecha de inicio es obligatoria")
    private LocalDate fechaInicio;

    private LocalDate fechaFin;

    @NotNull(message = "El presupuesto total es obligatorio")
    @DecimalMin(value = "100.00", message = "El presupuesto debe ser mayor a 100")
    @DecimalMax(value = "1000000.00", message = "El presupuesto no puede exceder 1,000,000")
    private BigDecimal presupuestoTotal;

    private EstadoProyecto estado;
    private PrioridadProyecto prioridad;

    @NotBlank(message = "El cliente responsable es obligatorio")
    @Size(max = 150, message = "El cliente responsable no debe exceder 150 caracteres")
    private String clienteResponsable;

    @Email(message = "El email del responsable debe tener un formato válido")
    private String emailResponsable;

    @Pattern(regexp = "^[+]?[0-9]{8,15}$", message = "El teléfono debe tener un formato válido")
    private String telefonoResponsable;

    @Size(max = 255, message = "La ubicación no debe exceder 255 caracteres")
    private String ubicacion;

    @Size(max = 1000, message = "Las observaciones no deben exceder 1000 caracteres")
    private String observaciones;

    // Constructores
    public ProyectoCreateDTO() {}

    // Getters y Setters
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
}
