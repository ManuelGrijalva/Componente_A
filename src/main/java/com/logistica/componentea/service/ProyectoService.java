package com.logistica.componentea.service;

import com.logistica.componentea.dto.ProyectoCreateDTO;
import com.logistica.componentea.dto.ProyectoResponseDTO;
import com.logistica.componentea.entity.Proyecto;
import com.logistica.componentea.entity.Proyecto.EstadoProyecto;
import com.logistica.componentea.entity.Proyecto.PrioridadProyecto;
import com.logistica.componentea.mapper.ProyectoMapper;
import com.logistica.componentea.repository.ProyectoRepository;
import com.logistica.componentec.exception.ConflictoNegocioException;
import com.logistica.componentec.exception.RecursoNoEncontradoException;
import com.logistica.componentec.exception.SolicitudInvalidaException;
import com.logistica.componentec.utils.CalculadoraUtils;
import com.logistica.componentec.validation.ValidacionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Servicio para gestión de proyectos empresariales
 */
@Service
@Transactional
public class ProyectoService {

    private final ProyectoRepository proyectoRepository;
    private final ProyectoMapper proyectoMapper;

    public ProyectoService(ProyectoRepository proyectoRepository, ProyectoMapper proyectoMapper) {
        this.proyectoRepository = proyectoRepository;
        this.proyectoMapper = proyectoMapper;
    }

    /**
     * Crear nuevo proyecto
     */
    public ProyectoResponseDTO crearProyecto(ProyectoCreateDTO dto) {
        // Validaciones
        validarDatosProyecto(dto);
        validarCodigoUnico(dto.getCodigoProyecto(), null);

        // Aplicar cálculos empresariales si es necesario
        if (dto.getPresupuestoTotal() != null) {
            CalculadoraUtils.ResultadoCalculoEmpresarial calculo =
                CalculadoraUtils.calcularTotalEmpresarial(dto.getPresupuestoTotal());
            // Log o almacenamiento de información de descuentos si es necesario
        }

        Proyecto proyecto = proyectoMapper.toEntity(dto);
        proyecto = proyectoRepository.save(proyecto);

        return proyectoMapper.toResponseDTO(proyecto);
    }

    /**
     * Obtener proyecto por ID
     */
    @Transactional(readOnly = true)
    public ProyectoResponseDTO obtenerProyectoPorId(Long id) {
        ValidacionUtils.validarIdObligatorio(id, "Proyecto");

        Proyecto proyecto = proyectoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Proyecto", id));

        return proyectoMapper.toResponseDTO(proyecto);
    }

    /**
     * Obtener proyecto por código
     */
    @Transactional(readOnly = true)
    public ProyectoResponseDTO obtenerProyectoPorCodigo(String codigo) {
        if (!ValidacionUtils.validarTextoNoVacio(codigo)) {
            throw new SolicitudInvalidaException("El código del proyecto es obligatorio");
        }

        Proyecto proyecto = proyectoRepository.findByCodigoProyecto(codigo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Proyecto", "código", codigo));

        return proyectoMapper.toResponseDTO(proyecto);
    }

    /**
     * Actualizar proyecto
     */
    public ProyectoResponseDTO actualizarProyecto(Long id, ProyectoCreateDTO dto) {
        ValidacionUtils.validarIdObligatorio(id, "Proyecto");
        validarDatosProyecto(dto);

        Proyecto proyecto = proyectoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Proyecto", id));

        // Validar código único si ha cambiado
        if (!proyecto.getCodigoProyecto().equals(dto.getCodigoProyecto())) {
            validarCodigoUnico(dto.getCodigoProyecto(), id);
        }

        proyectoMapper.updateEntity(proyecto, dto);
        proyecto = proyectoRepository.save(proyecto);

        return proyectoMapper.toResponseDTO(proyecto);
    }

    /**
     * Eliminar proyecto
     */
    public void eliminarProyecto(Long id) {
        ValidacionUtils.validarIdObligatorio(id, "Proyecto");

        Proyecto proyecto = proyectoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Proyecto", id));

        // Validar que no tenga recursos activos
        if (proyecto.getRecursos() != null && !proyecto.getRecursos().isEmpty()) {
            throw new ConflictoNegocioException(
                "No se puede eliminar el proyecto porque tiene recursos asignados");
        }

        proyectoRepository.delete(proyecto);
    }

    /**
     * Listar todos los proyectos con paginación
     */
    @Transactional(readOnly = true)
    public Page<ProyectoResponseDTO> listarProyectos(int pagina, int tamaño, String ordenarPor, String direccion) {
        Sort.Direction dir = "desc".equalsIgnoreCase(direccion) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(pagina, tamaño, Sort.by(dir, ordenarPor));

        Page<Proyecto> proyectos = proyectoRepository.findAll(pageable);
        return proyectos.map(proyectoMapper::toResponseDTOSinRecursos);
    }

    /**
     * Buscar proyectos por múltiples criterios
     */
    @Transactional(readOnly = true)
    public Page<ProyectoResponseDTO> buscarProyectos(String nombre, EstadoProyecto estado,
                                                    PrioridadProyecto prioridad, String clienteResponsable,
                                                    int pagina, int tamaño) {
        Pageable pageable = PageRequest.of(pagina, tamaño, Sort.by("fechaCreacion").descending());

        Page<Proyecto> proyectos = proyectoRepository.findByCriteriosMultiples(
            nombre, estado, prioridad, clienteResponsable, pageable);

        return proyectos.map(proyectoMapper::toResponseDTOSinRecursos);
    }

    /**
     * Obtener proyectos activos
     */
    @Transactional(readOnly = true)
    public List<ProyectoResponseDTO> obtenerProyectosActivos() {
        List<Proyecto> proyectos = proyectoRepository.findProyectosActivos();
        return proyectoMapper.toResponseDTOList(proyectos);
    }

    /**
     * Obtener proyectos por estado
     */
    @Transactional(readOnly = true)
    public List<ProyectoResponseDTO> obtenerProyectosPorEstado(EstadoProyecto estado) {
        if (estado == null) {
            throw new SolicitudInvalidaException("El estado es obligatorio");
        }

        List<Proyecto> proyectos = proyectoRepository.findByEstado(estado);
        return proyectoMapper.toResponseDTOList(proyectos);
    }

    /**
     * Obtener estadísticas de proyectos
     */
    @Transactional(readOnly = true)
    public Map<String, Object> obtenerEstadisticas() {
        Map<String, Object> estadisticas = new HashMap<>();

        // Estadísticas generales
        Object[] stats = proyectoRepository.getEstadisticasGenerales();
        if (stats != null && stats.length >= 4) {
            estadisticas.put("totalProyectos", stats[0]);
            estadisticas.put("presupuestoTotal", stats[1]);
            estadisticas.put("presupuestoGastado", stats[2]);
            estadisticas.put("presupuestoPromedio", stats[3]);
        }

        // Conteo por estado
        List<Object[]> conteoPorEstado = proyectoRepository.countProyectosPorEstado();
        Map<String, Long> estadoMap = new HashMap<>();
        for (Object[] fila : conteoPorEstado) {
            estadoMap.put(fila[0].toString(), (Long) fila[1]);
        }
        estadisticas.put("proyectosPorEstado", estadoMap);

        // Suma de presupuesto por estado
        List<Object[]> presupuestoPorEstado = proyectoRepository.sumPresupuestoPorEstado();
        Map<String, BigDecimal> presupuestoMap = new HashMap<>();
        for (Object[] fila : presupuestoPorEstado) {
            presupuestoMap.put(fila[0].toString(), (BigDecimal) fila[1]);
        }
        estadisticas.put("presupuestoPorEstado", presupuestoMap);

        // Proyectos próximos a vencer
        LocalDate hoy = LocalDate.now();
        LocalDate proximos30Dias = hoy.plusDays(30);
        List<Proyecto> proximosAVencer = proyectoRepository.findProyectosProximosAVencer(hoy, proximos30Dias);
        estadisticas.put("proyectosProximosAVencer", proximosAVencer.size());

        // Proyectos fuera de presupuesto
        List<Proyecto> fueraDePresupuesto = proyectoRepository.findProyectosFueraDePresupuesto();
        estadisticas.put("proyectosFueraDePresupuesto", fueraDePresupuesto.size());

        return estadisticas;
    }

    /**
     * Cambiar estado de proyecto
     */
    public ProyectoResponseDTO cambiarEstado(Long id, EstadoProyecto nuevoEstado) {
        ValidacionUtils.validarIdObligatorio(id, "Proyecto");
        if (nuevoEstado == null) {
            throw new SolicitudInvalidaException("El nuevo estado es obligatorio");
        }

        Proyecto proyecto = proyectoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Proyecto", id));

        proyecto.setEstado(nuevoEstado);
        proyecto = proyectoRepository.save(proyecto);

        return proyectoMapper.toResponseDTO(proyecto);
    }

    // Métodos privados de validación
    private void validarDatosProyecto(ProyectoCreateDTO dto) {
        if (dto == null) {
            throw new SolicitudInvalidaException("Los datos del proyecto son obligatorios");
        }

        ValidacionUtils.validarNombreEmpresarialObligatorio(dto.getNombre(), "nombre");
        ValidacionUtils.validarTextoNoVacio(dto.getCodigoProyecto());
        ValidacionUtils.validarMontoEmpresarialObligatorio(dto.getPresupuestoTotal(), "presupuestoTotal");

        // Validar email solo si se proporciona (campo opcional)
        if (dto.getEmailResponsable() != null && !dto.getEmailResponsable().trim().isEmpty()) {
            ValidacionUtils.validarEmailObligatorio(dto.getEmailResponsable(), "emailResponsable");
        }

        if (dto.getFechaFin() != null && dto.getFechaInicio() != null) {
            ValidacionUtils.validarRangoFechasObligatorio(dto.getFechaInicio(), dto.getFechaFin());
        }
    }

    private void validarCodigoUnico(String codigo, Long idExcluir) {
        if (proyectoRepository.existsByCodigoProyecto(codigo)) {
            // Si es actualización, verificar que no sea el mismo proyecto
            if (idExcluir != null) {
                Proyecto existente = proyectoRepository.findByCodigoProyecto(codigo).orElse(null);
                if (existente != null && !existente.getId().equals(idExcluir)) {
                    throw new ConflictoNegocioException("Proyecto", "código", codigo);
                }
            } else {
                throw new ConflictoNegocioException("Proyecto", "código", codigo);
            }
        }
    }
}
