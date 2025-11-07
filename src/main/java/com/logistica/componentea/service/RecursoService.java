package com.logistica.componentea.service;

import com.logistica.componentea.dto.RecursoCreateDTO;
import com.logistica.componentea.dto.RecursoResponseDTO;
import com.logistica.componentea.entity.Proyecto;
import com.logistica.componentea.entity.Recurso;
import com.logistica.componentea.entity.Recurso.TipoRecurso;
import com.logistica.componentea.entity.Recurso.EstadoRecurso;
import com.logistica.componentea.mapper.RecursoMapper;
import com.logistica.componentea.repository.ProyectoRepository;
import com.logistica.componentea.repository.RecursoRepository;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Servicio para gestión de recursos empresariales
 */
@Service
@Transactional
public class RecursoService {

    private final RecursoRepository recursoRepository;
    private final ProyectoRepository proyectoRepository;
    private final RecursoMapper recursoMapper;

    public RecursoService(RecursoRepository recursoRepository,
                         ProyectoRepository proyectoRepository,
                         RecursoMapper recursoMapper) {
        this.recursoRepository = recursoRepository;
        this.proyectoRepository = proyectoRepository;
        this.recursoMapper = recursoMapper;
    }

    /**
     * Crear nuevo recurso
     */
    public RecursoResponseDTO crearRecurso(RecursoCreateDTO dto) {
        validarDatosRecurso(dto);

        // Verificar que el proyecto existe
        Proyecto proyecto = proyectoRepository.findById(dto.getProyectoId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Proyecto", dto.getProyectoId()));

        // Aplicar cálculos empresariales si es necesario
        if (dto.getCostoUnitario() != null && dto.getCantidad() != null) {
            BigDecimal costoTotal = dto.getCostoUnitario().multiply(BigDecimal.valueOf(dto.getCantidad()));
            CalculadoraUtils.ResultadoCalculoEmpresarial calculo =
                CalculadoraUtils.calcularTotalEmpresarial(costoTotal);
        }

        Recurso recurso = recursoMapper.toEntity(dto);
        recurso.setProyecto(proyecto);

        // Actualizar presupuesto gastado del proyecto
        actualizarPresupuestoProyecto(proyecto, recurso.getCostoTotal());

        recurso = recursoRepository.save(recurso);
        proyectoRepository.save(proyecto);

        return recursoMapper.toResponseDTO(recurso);
    }

    /**
     * Obtener recurso por ID
     */
    @Transactional(readOnly = true)
    public RecursoResponseDTO obtenerRecursoPorId(Long id) {
        ValidacionUtils.validarIdObligatorio(id, "Recurso");

        Recurso recurso = recursoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Recurso", id));

        return recursoMapper.toResponseDTO(recurso);
    }

    /**
     * Actualizar recurso
     */
    public RecursoResponseDTO actualizarRecurso(Long id, RecursoCreateDTO dto) {
        ValidacionUtils.validarIdObligatorio(id, "Recurso");
        validarDatosRecurso(dto);

        Recurso recurso = recursoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Recurso", id));

        // Guardar costo anterior para ajustar presupuesto del proyecto
        BigDecimal costoAnterior = recurso.getCostoTotal();

        // Verificar si cambió el proyecto
        if (!recurso.getProyecto().getId().equals(dto.getProyectoId())) {
            Proyecto nuevoProyecto = proyectoRepository.findById(dto.getProyectoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Proyecto", dto.getProyectoId()));

            // Ajustar presupuesto del proyecto anterior
            Proyecto proyectoAnterior = recurso.getProyecto();
            proyectoAnterior.setPresupuestoGastado(
                proyectoAnterior.getPresupuestoGastado().subtract(costoAnterior));
            proyectoRepository.save(proyectoAnterior);

            recurso.setProyecto(nuevoProyecto);
        }

        recursoMapper.updateEntity(recurso, dto);

        // Ajustar presupuesto con el nuevo costo
        BigDecimal diferenciaCosto = recurso.getCostoTotal().subtract(costoAnterior);
        actualizarPresupuestoProyecto(recurso.getProyecto(), diferenciaCosto);

        recurso = recursoRepository.save(recurso);
        proyectoRepository.save(recurso.getProyecto());

        return recursoMapper.toResponseDTO(recurso);
    }

    /**
     * Eliminar recurso
     */
    public void eliminarRecurso(Long id) {
        ValidacionUtils.validarIdObligatorio(id, "Recurso");

        Recurso recurso = recursoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Recurso", id));

        // Ajustar presupuesto del proyecto
        Proyecto proyecto = recurso.getProyecto();
        proyecto.setPresupuestoGastado(proyecto.getPresupuestoGastado().subtract(recurso.getCostoTotal()));
        proyectoRepository.save(proyecto);

        recursoRepository.delete(recurso);
    }

    /**
     * Listar todos los recursos con paginación
     */
    @Transactional(readOnly = true)
    public Page<RecursoResponseDTO> listarRecursos(int pagina, int tamaño, String ordenarPor, String direccion) {
        Sort.Direction dir = "desc".equalsIgnoreCase(direccion) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(pagina, tamaño, Sort.by(dir, ordenarPor));

        Page<Recurso> recursos = recursoRepository.findAll(pageable);
        return recursos.map(recursoMapper::toResponseDTO);
    }

    /**
     * Obtener recursos por proyecto
     */
    @Transactional(readOnly = true)
    public Page<RecursoResponseDTO> obtenerRecursosPorProyecto(Long proyectoId, int pagina, int tamaño) {
        ValidacionUtils.validarIdObligatorio(proyectoId, "Proyecto");

        Pageable pageable = PageRequest.of(pagina, tamaño, Sort.by("fechaCreacion").descending());
        Page<Recurso> recursos = recursoRepository.findByProyectoId(proyectoId, pageable);

        return recursos.map(recursoMapper::toResponseDTO);
    }

    /**
     * Buscar recursos por múltiples criterios
     */
    @Transactional(readOnly = true)
    public Page<RecursoResponseDTO> buscarRecursos(String nombre, TipoRecurso tipoRecurso,
                                                  EstadoRecurso estado, Long proyectoId, String proveedor,
                                                  int pagina, int tamaño) {
        Pageable pageable = PageRequest.of(pagina, tamaño, Sort.by("fechaCreacion").descending());

        Page<Recurso> recursos = recursoRepository.findByCriteriosMultiples(
            nombre, tipoRecurso, estado, proyectoId, proveedor, pageable);

        return recursos.map(recursoMapper::toResponseDTO);
    }

    /**
     * Obtener recursos disponibles
     */
    @Transactional(readOnly = true)
    public List<RecursoResponseDTO> obtenerRecursosDisponibles() {
        List<Recurso> recursos = recursoRepository.findRecursosDisponibles();
        return recursoMapper.toResponseDTOList(recursos);
    }

    /**
     * Obtener recursos con bajo stock
     */
    @Transactional(readOnly = true)
    public List<RecursoResponseDTO> obtenerRecursosConBajoStock(Integer umbral) {
        if (umbral == null || umbral < 0) {
            umbral = 5; // Umbral por defecto
        }

        List<Recurso> recursos = recursoRepository.findRecursosConBajoStock(umbral);
        return recursoMapper.toResponseDTOList(recursos);
    }

    /**
     * Utilizar recurso (reducir cantidad disponible)
     */
    public RecursoResponseDTO utilizarRecurso(Long id, Integer cantidadAUtilizar) {
        ValidacionUtils.validarIdObligatorio(id, "Recurso");

        if (cantidadAUtilizar == null || cantidadAUtilizar <= 0) {
            throw new SolicitudInvalidaException("La cantidad a utilizar debe ser positiva");
        }

        Recurso recurso = recursoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Recurso", id));

        recurso.utilizarRecurso(cantidadAUtilizar);
        recurso = recursoRepository.save(recurso);

        return recursoMapper.toResponseDTO(recurso);
    }

    /**
     * Obtener estadísticas de recursos
     */
    @Transactional(readOnly = true)
    public Map<String, Object> obtenerEstadisticas() {
        Map<String, Object> estadisticas = new HashMap<>();

        // Estadísticas generales
        Object[] stats = recursoRepository.getEstadisticasGenerales();
        if (stats != null && stats.length >= 5) {
            estadisticas.put("totalRecursos", stats[0]);
            estadisticas.put("costoTotal", stats[1]);
            estadisticas.put("costoPromedio", stats[2]);
            estadisticas.put("cantidadTotal", stats[3]);
            estadisticas.put("cantidadUtilizada", stats[4]);
        }

        // Conteo por tipo
        List<Object[]> conteoPorTipo = recursoRepository.countRecursosPorTipo();
        Map<String, Long> tipoMap = new HashMap<>();
        for (Object[] fila : conteoPorTipo) {
            tipoMap.put(fila[0].toString(), (Long) fila[1]);
        }
        estadisticas.put("recursosPorTipo", tipoMap);

        // Conteo por estado
        List<Object[]> conteoPorEstado = recursoRepository.countRecursosPorEstado();
        Map<String, Long> estadoMap = new HashMap<>();
        for (Object[] fila : conteoPorEstado) {
            estadoMap.put(fila[0].toString(), (Long) fila[1]);
        }
        estadisticas.put("recursosPorEstado", estadoMap);

        // Recursos con bajo stock
        List<Recurso> bajoStock = recursoRepository.findRecursosConBajoStock(5);
        estadisticas.put("recursosConBajoStock", bajoStock.size());

        return estadisticas;
    }

    // Métodos privados
    private void validarDatosRecurso(RecursoCreateDTO dto) {
        if (dto == null) {
            throw new SolicitudInvalidaException("Los datos del recurso son obligatorios");
        }

        ValidacionUtils.validarNombreEmpresarialObligatorio(dto.getNombre(), "nombre");
        ValidacionUtils.validarMontoEmpresarialObligatorio(dto.getCostoUnitario(), "costoUnitario");
        ValidacionUtils.validarIdObligatorio(dto.getProyectoId(), "Proyecto");

        if (dto.getCantidad() == null || dto.getCantidad() <= 0) {
            throw new SolicitudInvalidaException("La cantidad debe ser positiva");
        }

        if (dto.getTipoRecurso() == null) {
            throw new SolicitudInvalidaException("El tipo de recurso es obligatorio");
        }
    }

    private void actualizarPresupuestoProyecto(Proyecto proyecto, BigDecimal costoAdicional) {
        if (costoAdicional != null && costoAdicional.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal presupuestoActual = proyecto.getPresupuestoGastado() != null ?
                proyecto.getPresupuestoGastado() : BigDecimal.ZERO;
            proyecto.setPresupuestoGastado(presupuestoActual.add(costoAdicional));
        }
    }
}
