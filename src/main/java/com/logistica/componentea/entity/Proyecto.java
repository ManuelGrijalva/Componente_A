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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Entidad Proyecto para el sistema de gestión empresarial de logística
 */
@Entity
@Table(name = "proyectos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Proyecto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del proyecto es obligatorio")
    @Size(min = 2, max = 150, message = "El nombre debe tener entre 2 y 150 caracteres")
    @Column(nullable = false, length = 150)
    private String nombre;

    @NotBlank(message = "El código del proyecto es obligatorio")
    @Pattern(regexp = "^[A-Z]{2,3}-[0-9]{4,6}$", message = "El código debe tener formato PR-001234")
    @Column(name = "codigo_proyecto", nullable = false, unique = true, length = 20)
    private String codigoProyecto;

    @Size(max = 500, message = "La descripción no debe exceder 500 caracteres")
    @Column(length = 500)
    private String descripcion;

    @NotNull(message = "La fecha de inicio es obligatoria")
    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDate fechaFin;

    @NotNull(message = "El presupuesto total es obligatorio")
    @DecimalMin(value = "100.00", message = "El presupuesto debe ser mayor a 100")
    @DecimalMax(value = "1000000.00", message = "El presupuesto no puede exceder 1,000,000")
    @Digits(integer = 10, fraction = 2, message = "El presupuesto debe tener máximo 10 enteros y 2 decimales")
    @Column(name = "presupuesto_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal presupuestoTotal;

    @Column(name = "presupuesto_gastado", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal presupuestoGastado = BigDecimal.ZERO;

    @Column(name = "presupuesto_disponible", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal presupuestoDisponible = BigDecimal.ZERO;

    @Column(name = "estado", nullable = false)
    @Enumerated(EnumType.STRING)
    private EstadoProyecto estado = EstadoProyecto.PLANIFICACION;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PrioridadProyecto prioridad = PrioridadProyecto.MEDIA;

    @NotBlank(message = "El cliente responsable es obligatorio")
    @Size(max = 150, message = "El cliente responsable no debe exceder 150 caracteres")
    @Column(name = "cliente_responsable", nullable = false, length = 150)
    private String clienteResponsable;

    @Email(message = "El email del responsable debe tener un formato válido")
    @Column(name = "email_responsable", length = 150)
    private String emailResponsable;

    @Pattern(regexp = "^[+]?[0-9]{8,15}$", message = "El teléfono debe tener un formato válido")
    @Column(name = "telefono_responsable", length = 20)
    private String telefonoResponsable;

    @Size(max = 255, message = "La ubicación no debe exceder 255 caracteres")
    @Column(length = 255)
    private String ubicacion;

    @Size(max = 1000, message = "Las observaciones no deben exceder 1000 caracteres")
    @Column(length = 1000)
    private String observaciones;

    @OneToMany(mappedBy = "proyecto", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Recurso> recursos;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    // Métodos de negocio
    @PrePersist
    @PreUpdate
    private void calcularPresupuestoDisponible() {
        if (this.presupuestoTotal != null && this.presupuestoGastado != null) {
            this.presupuestoDisponible = this.presupuestoTotal.subtract(this.presupuestoGastado);
        }
    }

    /**
     * Calcula el porcentaje de avance del proyecto basado en presupuesto gastado
     */
    public BigDecimal calcularPorcentajeAvance() {
        if (presupuestoTotal == null || presupuestoTotal.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal gastado = (presupuestoGastado == null) ? BigDecimal.ZERO : presupuestoGastado;
        return gastado.divide(presupuestoTotal, 4, java.math.RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
    }

    /**
     * Verifica si el proyecto está dentro del presupuesto
     */
    public boolean estaDentroDelPresupuesto() {
        return presupuestoGastado != null &&
               presupuestoTotal != null &&
               presupuestoGastado.compareTo(presupuestoTotal) <= 0;
    }

    public enum EstadoProyecto {
        PLANIFICACION("En Planificación"),
        EN_CURSO("En Curso"),
        EN_PAUSA("En Pausa"),
        COMPLETADO("Completado"),
        CANCELADO("Cancelado"),
        REVISION("En Revisión");

        private final String descripcion;

        EstadoProyecto(String descripcion) {
            this.descripcion = descripcion;
        }

        public String getDescripcion() {
            return descripcion;
        }
    }

    public enum PrioridadProyecto {
        BAJA("Baja"),
        MEDIA("Media"),
        ALTA("Alta"),
        CRITICA("Crítica");

        private final String descripcion;

        PrioridadProyecto(String descripcion) {
            this.descripcion = descripcion;
        }

        public String getDescripcion() {
            return descripcion;
        }
    }
}
