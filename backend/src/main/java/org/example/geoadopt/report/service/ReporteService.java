package org.example.geoadopt.report.service;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.example.geoadopt.common.error.ApiException;
import org.example.geoadopt.report.dto.ReporteRequest;
import org.example.geoadopt.report.dto.ReporteResponse;
import org.example.geoadopt.report.dto.ReporteUpdateRequest;
import org.example.geoadopt.report.entity.EstadoReporte;
import org.example.geoadopt.report.entity.Reporte;
import org.example.geoadopt.report.mapper.ReporteMapper;
import org.example.geoadopt.report.repository.ReporteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReporteService {
    static final int MAX_REPORTES_ABIERTOS = 3;

    static final Set<EstadoReporte> ESTADOS_ABIERTOS =
            EnumSet.of(EstadoReporte.ENVIADO, EstadoReporte.ASIGNADO, EstadoReporte.EN_RESCATE);

    static final Set<EstadoReporte> ESTADOS_MODIFICABLES =
            EnumSet.of(EstadoReporte.ENVIADO, EstadoReporte.ASIGNADO);

    private final ReporteRepository repositorio;
    private final ReporteMapper mapper;

    public ReporteService(ReporteRepository repositorio, ReporteMapper mapper) {
        this.repositorio = repositorio;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<ReporteResponse> listar(String estadoTexto, Integer idUsuario) {
        EstadoReporte estado = null;
        if (estadoTexto != null && !estadoTexto.isBlank()) {
            estado = EstadoReporte.desdeTexto(estadoTexto);
            if (estado == null) {
                throw ApiException.peticionIncorrecta("Estado no válido: '" + estadoTexto
                        + "'. Valores posibles: enviado, asignado, en_rescate, rescatado, cerrado");
            }
        }

        List<Reporte> reportes;
        if (estado != null && idUsuario != null) {
            reportes = repositorio.findByIdUsuarioAndEstadoOrderByIdAsc(idUsuario, estado);
        } else if (estado != null) {
            reportes = repositorio.findByEstadoOrderByIdAsc(estado);
        } else if (idUsuario != null) {
            reportes = repositorio.findByIdUsuarioOrderByIdAsc(idUsuario);
        } else {
            reportes = repositorio.findAllByOrderByIdAsc();
        }
        return reportes.stream().map(mapper::aRespuesta).toList();
    }

    @Transactional(readOnly = true)
    public ReporteResponse obtener(Integer id) {
        return mapper.aRespuesta(buscar(id));
    }

    @Transactional
    public ReporteResponse crear(ReporteRequest datos) {
        if (!repositorio.existeUsuario(datos.idUsuario())) {
            throw ApiException.peticionIncorrecta("No existe ningún usuario con id " + datos.idUsuario());
        }

        if (datos.fotos() == null || datos.fotos().isEmpty()) {
            throw ApiException.peticionIncorrecta("Todo reporte necesita ubicación y al menos una foto (RN-02)");
        }

        long abiertos = repositorio.countByIdUsuarioAndEstadoIn(datos.idUsuario(), ESTADOS_ABIERTOS);
        if (abiertos >= MAX_REPORTES_ABIERTOS) {
            throw ApiException.conflicto("Ya tienes " + MAX_REPORTES_ABIERTOS
                    + " reportes abiertos. Cierra alguno para crear otro (RN-01)");
        }

        Reporte reporte = mapper.aEntidad(datos);

        repositorio.buscarRefugioMasCercanoConPlazas(datos.latitud(), datos.longitud())
                .ifPresentOrElse(idRefugio -> {
                    reporte.setIdRefugio(idRefugio);
                    reporte.setEstado(EstadoReporte.ASIGNADO);
                }, () -> reporte.setEstado(EstadoReporte.ENVIADO));

        return mapper.aRespuesta(repositorio.save(reporte));
    }

    @Transactional
    public ReporteResponse modificar(Integer id, ReporteUpdateRequest datos) {
        Reporte reporte = buscar(id);
        if (!ESTADOS_MODIFICABLES.contains(reporte.getEstado())) {
            throw ApiException.conflicto("El reporte está '" + reporte.getEstado().texto()
                    + "': solo se puede modificar mientras esté enviado o asignado");
        }
        mapper.actualizar(reporte, datos);
        return mapper.aRespuesta(repositorio.save(reporte));
    }

    @Transactional
    public ReporteResponse cancelar(Integer id) {
        Reporte reporte = buscar(id);
        if (reporte.getEstado() == EstadoReporte.CERRADO) {
            throw ApiException.conflicto("El reporte ya está cerrado");
        }
        if (reporte.getEstado() == EstadoReporte.RESCATADO) {
            throw ApiException.conflicto("No se puede cancelar un reporte cuyo animal ya ha sido rescatado");
        }
        reporte.setEstado(EstadoReporte.CERRADO);
        return mapper.aRespuesta(repositorio.save(reporte));
    }

    private Reporte buscar(Integer id) {
        return repositorio.findById(id)
                .orElseThrow(() -> ApiException.noEncontrado("Reporte no encontrado"));
    }
}
