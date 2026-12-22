package org.example.geoadopt.report.service;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.example.geoadopt.common.error.ApiException;
import org.example.geoadopt.common.security.UsuarioSesion;
import org.example.geoadopt.report.dto.ReporteRequest;
import org.example.geoadopt.report.dto.ReporteResponse;
import org.example.geoadopt.report.dto.ReporteUpdateRequest;
import org.example.geoadopt.report.entity.EstadoReporte;
import org.example.geoadopt.report.entity.Reporte;
import org.example.geoadopt.report.mapper.ReporteMapper;
import org.example.geoadopt.report.repository.ReporteRepository;
import org.example.geoadopt.shelter.entity.Refugio;
import org.example.geoadopt.shelter.repository.RefugioRepository;
import org.example.geoadopt.user.repository.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReporteService {
    static final int MAX_REPORTES_ABIERTOS = 3;

    static final Set<EstadoReporte> ESTADOS_MODIFICABLES =
            EnumSet.of(EstadoReporte.ENVIADO, EstadoReporte.ASIGNADO);

    private final ReporteRepository repositorio;
    private final RefugioRepository refugios;
    private final UsuarioRepository usuarios;
    private final ReporteMapper mapper;

    public ReporteService(ReporteRepository repositorio, RefugioRepository refugios,
                          UsuarioRepository usuarios, ReporteMapper mapper) {
        this.repositorio = repositorio;
        this.refugios = refugios;
        this.usuarios = usuarios;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<ReporteResponse> listar(String estadoTexto, Integer idUsuario, UsuarioSesion sesion) {
        EstadoReporte estado = leerEstado(estadoTexto);
        if (idUsuario != null) {
            return listarDeUsuario(idUsuario, estadoTexto, sesion);
        }
        if (sesion.esAdmin()) {
            return buscarTodos(estado, null);
        }
        Specification<Reporte> visibles = deUsuario(sesion.id());
        Integer idRefugio = refugios.findByIdUsuario(sesion.id()).map(Refugio::getId).orElse(null);
        if (idRefugio != null) {
            visibles = visibles.or(deRefugio(idRefugio));
        }
        return buscarTodos(estado, visibles);
    }

    @Transactional(readOnly = true)
    public List<ReporteResponse> listarDeUsuario(Integer idUsuario, String estadoTexto, UsuarioSesion sesion) {
        if (!sesion.esAdminOEs(idUsuario)) {
            throw ApiException.sinPermiso();
        }
        if (!usuarios.existsById(idUsuario)) {
            throw ApiException.noEncontrado("Usuario no encontrado");
        }
        return buscarTodos(leerEstado(estadoTexto), deUsuario(idUsuario));
    }

    @Transactional(readOnly = true)
    public List<ReporteResponse> listarDeRefugio(Integer idRefugio, String estadoTexto, UsuarioSesion sesion) {
        Refugio refugio = refugios.findById(idRefugio)
                .orElseThrow(() -> ApiException.noEncontrado("Refugio no encontrado"));
        if (!sesion.esAdminOEs(refugio.getIdUsuario())) {
            throw ApiException.sinPermiso();
        }
        return buscarTodos(leerEstado(estadoTexto), deRefugio(idRefugio));
    }

    @Transactional(readOnly = true)
    public ReporteResponse obtener(Integer id, UsuarioSesion sesion) {
        Reporte reporte = buscar(id);
        Refugio refugio = reporte.getRefugio();
        boolean esSuRefugio = refugio != null && sesion.id().equals(refugio.getIdUsuario());
        if (!esSuRefugio && !sesion.esAdminOEs(reporte.getIdUsuario())) {
            throw ApiException.sinPermiso();
        }
        return mapper.aRespuesta(reporte);
    }

    @Transactional
    public ReporteResponse crear(ReporteRequest datos, UsuarioSesion sesion) {
        if (!usuarios.existsById(sesion.id())) {
            throw ApiException.noAutenticado("Sesión caducada o token no válido");
        }

        if (datos.fotos() == null || datos.fotos().isEmpty()) {
            throw ApiException.peticionIncorrecta("Todo reporte necesita ubicación y al menos una foto (RN-02)");
        }

        long abiertos = repositorio.countByIdUsuarioAndEstadoIn(sesion.id(), EstadoReporte.ABIERTOS);
        if (abiertos >= MAX_REPORTES_ABIERTOS) {
            throw ApiException.conflicto("Ya tienes " + MAX_REPORTES_ABIERTOS
                    + " reportes abiertos. Cierra alguno para crear otro (RN-01)");
        }

        Reporte reporte = mapper.aEntidad(datos, sesion.id());

        repositorio.buscarRefugioMasCercanoConPlazas(datos.latitud(), datos.longitud())
                .flatMap(refugios::findById)
                .ifPresentOrElse(refugio -> {
                    reporte.setRefugio(refugio);
                    reporte.setEstado(EstadoReporte.ASIGNADO);
                }, () -> reporte.setEstado(EstadoReporte.ENVIADO));

        return mapper.aRespuesta(repositorio.save(reporte));
    }

    @Transactional
    public ReporteResponse modificar(Integer id, ReporteUpdateRequest datos, UsuarioSesion sesion) {
        Reporte reporte = buscarPropio(id, sesion);
        if (!ESTADOS_MODIFICABLES.contains(reporte.getEstado())) {
            throw ApiException.conflicto("El reporte está '" + reporte.getEstado().texto()
                    + "': solo se puede modificar mientras esté enviado o asignado");
        }
        mapper.actualizar(reporte, datos);
        return mapper.aRespuesta(repositorio.save(reporte));
    }

    @Transactional
    public ReporteResponse cancelar(Integer id, UsuarioSesion sesion) {
        Reporte reporte = buscarPropio(id, sesion);
        if (reporte.getEstado() == EstadoReporte.CERRADO) {
            throw ApiException.conflicto("El reporte ya está cerrado");
        }
        if (reporte.getEstado() == EstadoReporte.RESCATADO) {
            throw ApiException.conflicto("No se puede cancelar un reporte cuyo animal ya ha sido rescatado");
        }
        reporte.setEstado(EstadoReporte.CERRADO);
        return mapper.aRespuesta(repositorio.save(reporte));
    }

    private List<ReporteResponse> buscarTodos(EstadoReporte estado, Specification<Reporte> filtro) {
        Specification<Reporte> consulta = filtro != null ? filtro : Specification.unrestricted();
        if (estado != null) {
            consulta = consulta.and((reporte, q, cb) -> cb.equal(reporte.get("estado"), estado));
        }
        return repositorio.findAll(consulta, Sort.by("id")).stream().map(mapper::aRespuesta).toList();
    }

    private static Specification<Reporte> deUsuario(Integer idUsuario) {
        return (reporte, q, cb) -> cb.equal(reporte.get("idUsuario"), idUsuario);
    }

    private static Specification<Reporte> deRefugio(Integer idRefugio) {
        return (reporte, q, cb) -> cb.equal(reporte.get("refugio").get("id"), idRefugio);
    }

    private static EstadoReporte leerEstado(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        EstadoReporte estado = EstadoReporte.desdeTexto(texto);
        if (estado == null) {
            throw ApiException.peticionIncorrecta("Estado no válido: '" + texto
                    + "'. Valores posibles: enviado, asignado, en_rescate, rescatado, cerrado");
        }
        return estado;
    }

    private Reporte buscarPropio(Integer id, UsuarioSesion sesion) {
        Reporte reporte = buscar(id);
        if (!sesion.esAdminOEs(reporte.getIdUsuario())) {
            throw ApiException.sinPermiso();
        }
        return reporte;
    }

    private Reporte buscar(Integer id) {
        return repositorio.findById(id)
                .orElseThrow(() -> ApiException.noEncontrado("Reporte no encontrado"));
    }
}
