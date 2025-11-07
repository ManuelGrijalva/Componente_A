package com.logistica.componentea.config;

import com.logistica.componentea.entity.Proyecto;
import com.logistica.componentea.entity.Recurso;
import com.logistica.componentea.repository.ProyectoRepository;
import com.logistica.componentea.repository.RecursoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataLoader.class);

    @Autowired
    private ProyectoRepository proyectoRepository;

    @Autowired
    private RecursoRepository recursoRepository;

    @Override
    public void run(String... args) throws Exception {
        logger.info("Iniciando carga de datos de prueba (DataLoader)");

        try {
            // Verificar si ya hay datos
            if (proyectoRepository.count() == 0) {
                cargarProyectos();
                logger.info("Proyectos cargados correctamente");
            } else {
                logger.info("Los proyectos ya existen, omitiendo carga");
            }

            if (recursoRepository.count() == 0) {
                cargarRecursos();
                logger.info("Recursos cargados correctamente");
            } else {
                logger.info("Los recursos ya existen, omitiendo carga");
            }

            logger.info("Carga de datos completada");

        } catch (Exception e) {
            logger.error("Error cargando datos: {}", e.getMessage(), e);
        }
    }

    private void cargarProyectos() {
        // Proyecto 1
        Proyecto proyecto1 = new Proyecto();
        proyecto1.setNombre("Sistema ERP Empresarial 2024");
        proyecto1.setCodigoProyecto("ERP-001234");
        proyecto1.setDescripcion("Implementación completa de sistema ERP para gestión empresarial integral");
        proyecto1.setFechaInicio(LocalDate.of(2024, 1, 15));
        proyecto1.setFechaFin(LocalDate.of(2024, 12, 31));
        proyecto1.setPresupuestoTotal(new BigDecimal("75000.00"));
        proyecto1.setPresupuestoGastado(new BigDecimal("15000.00"));
        proyecto1.setClienteResponsable("Ana García Martínez");
        proyecto1.setEmailResponsable("ana.garcia@empresa.com");
        proyecto1.setPrioridad(Proyecto.PrioridadProyecto.ALTA);
        proyecto1.setUbicacion("Oficina Central - Torre A");
        proyecto1.setEstado(Proyecto.EstadoProyecto.EN_CURSO);
        proyectoRepository.save(proyecto1);

        // Proyecto 2
        Proyecto proyecto2 = new Proyecto();
        proyecto2.setNombre("Plataforma de Gestión Logística");
        proyecto2.setCodigoProyecto("LOG-005678");
        proyecto2.setDescripcion("Desarrollo de plataforma para optimización de procesos logísticos");
        proyecto2.setFechaInicio(LocalDate.of(2024, 2, 1));
        proyecto2.setFechaFin(LocalDate.of(2024, 8, 30));
        proyecto2.setPresupuestoTotal(new BigDecimal("45000.00"));
        proyecto2.setPresupuestoGastado(new BigDecimal("8000.00"));
        proyecto2.setClienteResponsable("Carlos Mendoza Silva");
        proyecto2.setEmailResponsable("carlos.mendoza@empresa.com");
        proyecto2.setPrioridad(Proyecto.PrioridadProyecto.MEDIA);
        proyecto2.setUbicacion("Centro de Distribución Norte");
        proyecto2.setEstado(Proyecto.EstadoProyecto.EN_CURSO);
        proyectoRepository.save(proyecto2);

        // Proyecto 3
        Proyecto proyecto3 = new Proyecto();
        proyecto3.setNombre("Portal de Servicios Corporativos");
        proyecto3.setCodigoProyecto("PSC-009876");
        proyecto3.setDescripcion("Creación de portal web para servicios internos corporativos");
        proyecto3.setFechaInicio(LocalDate.of(2024, 3, 10));
        proyecto3.setFechaFin(LocalDate.of(2024, 9, 15));
        proyecto3.setPresupuestoTotal(new BigDecimal("32000.00"));
        proyecto3.setPresupuestoGastado(new BigDecimal("5000.00"));
        proyecto3.setClienteResponsable("María López Rodríguez");
        proyecto3.setEmailResponsable("maria.lopez@empresa.com");
        proyecto3.setPrioridad(Proyecto.PrioridadProyecto.CRITICA);
        proyecto3.setUbicacion("Sede Principal");
        proyecto3.setEstado(Proyecto.EstadoProyecto.PLANIFICACION);
        proyectoRepository.save(proyecto3);

        logger.info("Proyectos de prueba insertados en Railway PostgreSQL");
    }

    private void cargarRecursos() {
        // Obtener proyectos para asociar recursos
        Proyecto proyecto1 = proyectoRepository.findByCodigoProyecto("ERP-001234").orElse(null);
        Proyecto proyecto2 = proyectoRepository.findByCodigoProyecto("LOG-005678").orElse(null);
        Proyecto proyecto3 = proyectoRepository.findByCodigoProyecto("PSC-009876").orElse(null);

        if (proyecto1 != null) {
            // Recursos para Proyecto ERP
            Recurso recurso1 = new Recurso();
            recurso1.setNombre("Desarrollador Senior Java/Spring");
            recurso1.setDescripcion("Especialista en desarrollo backend con Spring Boot y microservicios");
            recurso1.setTipoRecurso(Recurso.TipoRecurso.PERSONAL);
            recurso1.setCostoUnitario(new BigDecimal("120.00"));
            recurso1.setCantidad(160);
            recurso1.setCantidadUtilizada(45);
            recurso1.setProyecto(proyecto1);
            recurso1.setFechaAsignacion(LocalDateTime.of(2024, 1, 15, 9, 0));
            recurso1.setEstado(Recurso.EstadoRecurso.EN_USO);
            recurso1.setProveedor("TechCorp Solutions");
            recurso1.setUnidadMedida("horas");
            recurso1.setObservaciones("Experiencia mínima 5 años");
            recursoRepository.save(recurso1);

            Recurso recurso2 = new Recurso();
            recurso2.setNombre("Servidor Dell PowerEdge R740");
            recurso2.setDescripcion("Servidor de producción para base de datos y aplicaciones críticas");
            recurso2.setTipoRecurso(Recurso.TipoRecurso.EQUIPO);
            recurso2.setCostoUnitario(new BigDecimal("8500.00"));
            recurso2.setCantidad(2);
            recurso2.setCantidadUtilizada(1);
            recurso2.setProyecto(proyecto1);
            recurso2.setFechaAsignacion(LocalDateTime.of(2024, 1, 20, 10, 0));
            recurso2.setEstado(Recurso.EstadoRecurso.DISPONIBLE);
            recurso2.setProveedor("Dell Technologies");
            recurso2.setUnidadMedida("unidades");
            recurso2.setObservaciones("Incluye garantía extendida 3 años");
            recursoRepository.save(recurso2);
        }

        if (proyecto2 != null) {
            // Recursos para Proyecto Logística
            Recurso recurso3 = new Recurso();
            recurso3.setNombre("Analista de Sistemas Senior");
            recurso3.setDescripcion("Especialista en análisis y diseño de sistemas empresariales");
            recurso3.setTipoRecurso(Recurso.TipoRecurso.PERSONAL);
            recurso3.setCostoUnitario(new BigDecimal("95.00"));
            recurso3.setCantidad(200);
            recurso3.setCantidadUtilizada(50);
            recurso3.setProyecto(proyecto2);
            recurso3.setFechaAsignacion(LocalDateTime.of(2024, 2, 1, 8, 0));
            recurso3.setEstado(Recurso.EstadoRecurso.EN_USO);
            recurso3.setProveedor("Consultora Sistemas Pro");
            recurso3.setUnidadMedida("horas");
            recurso3.setObservaciones("Certificación en metodologías ágiles");
            recursoRepository.save(recurso3);

            Recurso recurso4 = new Recurso();
            recurso4.setNombre("Equipos de Networking Cisco");
            recurso4.setDescripcion("Switches y routers para infraestructura de red empresarial");
            recurso4.setTipoRecurso(Recurso.TipoRecurso.EQUIPO);
            recurso4.setCostoUnitario(new BigDecimal("3200.00"));
            recurso4.setCantidad(5);
            recurso4.setCantidadUtilizada(3);
            recurso4.setProyecto(proyecto2);
            recurso4.setFechaAsignacion(LocalDateTime.of(2024, 2, 15, 11, 0));
            recurso4.setEstado(Recurso.EstadoRecurso.EN_USO);
            recurso4.setProveedor("Cisco Systems");
            recurso4.setUnidadMedida("unidades");
            recurso4.setObservaciones("Configuración avanzada incluida");
            recursoRepository.save(recurso4);
        }

        if (proyecto3 != null) {
            // Recursos para Portal Corporativo
            Recurso recurso5 = new Recurso();
            recurso5.setNombre("Arquitecto de Software");
            recurso5.setDescripcion("Líder técnico para diseño de arquitectura de aplicaciones");
            recurso5.setTipoRecurso(Recurso.TipoRecurso.PERSONAL);
            recurso5.setCostoUnitario(new BigDecimal("150.00"));
            recurso5.setCantidad(120);
            recurso5.setCantidadUtilizada(0);
            recurso5.setProyecto(proyecto3);
            recurso5.setFechaAsignacion(LocalDateTime.of(2024, 3, 10, 9, 0));
            recurso5.setEstado(Recurso.EstadoRecurso.DISPONIBLE);
            recurso5.setProveedor("Architecture Experts Ltd");
            recurso5.setUnidadMedida("horas");
            recurso5.setObservaciones("Experiencia en microservicios y cloud");
            recursoRepository.save(recurso5);
        }

        logger.info("5 recursos de prueba insertados");
    }
}
