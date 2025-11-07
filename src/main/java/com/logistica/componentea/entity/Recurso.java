package com.logistica.componentea.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad Recurso para el sistema de gestión empresarial de logística
 */
@Entity
@Table(name = "recursos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Recurso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del recurso es obligatorio")
    @Size(min = 2, max = 150, message = "El nombre debe tener entre 2 y 150 caracteres")
    @Column(nullable = false, length = 150)
    private String nombre;

    @Size(max = 500, message = "La descripción no debe exceder 500 caracteres")
    @Column(length = 500)
    private String descripcion;

    @NotNull(message = "El tipo de recurso es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_recurso", nullable = false)
    private TipoRecurso tipoRecurso;

    @NotNull(message = "El costo unitario es obligatorio")
    @DecimalMin(value = "0.01", message = "El costo unitario debe ser mayor a 0")
    @Digits(integer = 10, fraction = 2, message = "El costo unitario debe tener máximo 10 enteros y 2 decimales")
    @Column(name = "costo_unitario", nullable = false, precision = 12, scale = 2)
    private BigDecimal costoUnitario;

    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser positiva")
    @Column(nullable = false)
    private Integer cantidad;

    @Column(name = "cantidad_utilizada")
    @Builder.Default
    private Integer cantidadUtilizada = 0;

    @Column(name = "cantidad_disponible")
    @Builder.Default
    private Integer cantidadDisponible = 0;

    @Column(name = "costo_total", precision = 12, scale = 2)
    private BigDecimal costoTotal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proyecto_id", nullable = false)
    @NotNull(message = "El proyecto es obligatorio")
    private Proyecto proyecto;

    @NotNull(message = "La fecha de asignación es obligatoria")
    @Column(name = "fecha_asignacion", nullable = false)
    private LocalDateTime fechaAsignacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoRecurso estado = EstadoRecurso.DISPONIBLE;

    @Size(max = 100, message = "El proveedor no debe exceder 100 caracteres")
    @Column(length = 100)
    private String proveedor;

    @Size(max = 50, message = "La unidad de medida no debe exceder 50 caracteres")
    @Column(name = "unidad_medida", length = 50)
    private String unidadMedida;

    @Size(max = 1000, message = "Las observaciones no deben exceder 1000 caracteres")
    @Column(length = 1000)
    private String observaciones;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    // Métodos de negocio
    @PrePersist
    @PreUpdate
    private void calcularTotales() {
        if (this.cantidad != null && this.costoUnitario != null) {
            this.costoTotal = this.costoUnitario.multiply(BigDecimal.valueOf(this.cantidad));
        }

        if (this.cantidad != null && this.cantidadUtilizada != null) {
            this.cantidadDisponible = this.cantidad - this.cantidadUtilizada;
        }
    }

    /**
     * Calcula el porcentaje de utilización del recurso
     */
    public BigDecimal calcularPorcentajeUtilizacion() {
        if (cantidad == null || cantidad == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(cantidadUtilizada)
                .divide(BigDecimal.valueOf(cantidad), 4, java.math.RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
    }

    /**
     * Verifica si el recurso tiene cantidad disponible
     */
    public boolean tieneDisponibilidad() {
        return cantidadDisponible != null && cantidadDisponible > 0;
    }

    /**
     * Utiliza una cantidad específica del recurso
     */
    public void utilizarRecurso(Integer cantidadAUtilizar) {
        if (cantidadAUtilizar == null || cantidadAUtilizar <= 0) {
            throw new IllegalArgumentException("La cantidad a utilizar debe ser positiva");
        }

        if (cantidadDisponible == null || cantidadDisponible < cantidadAUtilizar) {
            throw new IllegalArgumentException("No hay suficiente cantidad disponible");
        }

        this.cantidadUtilizada += cantidadAUtilizar;
        this.cantidadDisponible -= cantidadAUtilizar;

        if (this.cantidadDisponible == 0) {
            this.estado = EstadoRecurso.AGOTADO;
        }
    }

    public enum TipoRecurso {
        MATERIAL("Material"),
        EQUIPO("Equipo"),
        HERRAMIENTA("Herramienta"),
        PERSONAL("Personal"),
        SERVICIO("Servicio"),
        SOFTWARE("Software"),
        OTRO("Otro");

        private final String descripcion;

        TipoRecurso(String descripcion) {
            this.descripcion = descripcion;
        }

        public String getDescripcion() {
            return descripcion;
        }
    }

    public enum EstadoRecurso {
        DISPONIBLE("Disponible"),
        EN_USO("En Uso"),
        MANTENIMIENTO("En Mantenimiento"),
        AGOTADO("Agotado"),
        INACTIVO("Inactivo");

        private final String descripcion;

        EstadoRecurso(String descripcion) {
            this.descripcion = descripcion;
        }

        public String getDescripcion() {
            return descripcion;
        }
    }
}
