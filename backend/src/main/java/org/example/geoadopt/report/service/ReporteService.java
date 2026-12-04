package org.example.geoadopt.report.service;

import java.util.List;

import org.example.geoadopt.report.dto.ReporteRequest;
import org.example.geoadopt.report.dto.ReporteResponse;
import org.example.geoadopt.report.dto.ReporteUpdateRequest;
import org.example.geoadopt.report.entity.EstadoReporte;
import org.example.geoadopt.report.entity.Reporte;
import org.example.geoadopt.report.mapper.ReporteMapper;
import org.example.geoadopt.report.repository.ReporteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReporteService {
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
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado no válido: " + estadoTexto);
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
        Reporte reporte = mapper.aEntidad(datos);
        reporte.setEstado(EstadoReporte.ENVIADO);
        return mapper.aRespuesta(repositorio.save(reporte));
    }

    @Transactional
    public ReporteResponse modificar(Integer id, ReporteUpdateRequest datos) {
        Reporte reporte = buscar(id);
        mapper.actualizar(reporte, datos);
        return mapper.aRespuesta(repositorio.save(reporte));
    }

    @Transactional
    public ReporteResponse cancelar(Integer id) {
        Reporte reporte = buscar(id);
        reporte.setEstado(EstadoReporte.CERRADO);
        return mapper.aRespuesta(repositorio.save(reporte));
    }

    private Reporte buscar(Integer id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reporte no encontrado"));
    }
}
