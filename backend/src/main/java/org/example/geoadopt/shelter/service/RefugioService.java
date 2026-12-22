package org.example.geoadopt.shelter.service;

import java.util.List;
import java.util.Locale;

import org.example.geoadopt.common.error.ApiException;
import org.example.geoadopt.common.security.UsuarioSesion;
import org.example.geoadopt.report.entity.EstadoReporte;
import org.example.geoadopt.report.repository.ReporteRepository;
import org.example.geoadopt.shelter.dto.RefugioRequest;
import org.example.geoadopt.shelter.dto.RefugioResponse;
import org.example.geoadopt.shelter.entity.Refugio;
import org.example.geoadopt.shelter.mapper.RefugioMapper;
import org.example.geoadopt.shelter.repository.RefugioRepository;
import org.example.geoadopt.user.entity.Rol;
import org.example.geoadopt.user.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefugioService {
    private final RefugioRepository repositorio;
    private final ReporteRepository reportes;
    private final UsuarioRepository usuarios;
    private final RefugioMapper mapper;

    public RefugioService(RefugioRepository repositorio, ReporteRepository reportes,
                          UsuarioRepository usuarios, RefugioMapper mapper) {
        this.repositorio = repositorio;
        this.reportes = reportes;
        this.usuarios = usuarios;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<RefugioResponse> listar(Boolean verificado, UsuarioSesion sesion) {
        boolean admin = sesion != null && sesion.esAdmin();
        if (Boolean.FALSE.equals(verificado) && !admin) {
            throw sesion == null
                    ? ApiException.noAutenticado("Debes iniciar sesión")
                    : ApiException.sinPermiso();
        }

        List<Refugio> refugios = verificado == null && admin
                ? repositorio.findAllByOrderByIdAsc()
                : repositorio.findByVerificadoOrderByIdAsc(!Boolean.FALSE.equals(verificado));
        return refugios.stream().map(mapper::aRespuesta).toList();
    }

    @Transactional(readOnly = true)
    public RefugioResponse obtener(Integer id, UsuarioSesion sesion) {
        Refugio refugio = buscar(id);
        boolean puedeVerlo = refugio.isVerificado()
                || (sesion != null && sesion.esAdminOEs(refugio.getIdUsuario()));
        if (!puedeVerlo) {
            throw ApiException.noEncontrado("Refugio no encontrado");
        }
        return mapper.aRespuesta(refugio);
    }

    @Transactional
    public RefugioResponse crear(RefugioRequest datos, UsuarioSesion sesion) {
        if (!usuarios.existsById(sesion.id())) {
            throw ApiException.noAutenticado("Sesión caducada o token no válido");
        }
        if (repositorio.existsByIdUsuario(sesion.id())) {
            throw ApiException.conflicto("Ya tienes un refugio registrado");
        }
        comprobarCif(datos.cif(), null);

        Refugio refugio = new Refugio();
        refugio.setIdUsuario(sesion.id());
        mapper.copiar(datos, refugio);
        return mapper.aRespuesta(repositorio.save(refugio));
    }

    @Transactional
    public RefugioResponse modificar(Integer id, RefugioRequest datos, UsuarioSesion sesion) {
        Refugio refugio = buscarParaGestionar(id, sesion);
        comprobarCif(datos.cif(), id);
        long ocupadas = repositorio.contarPlazasOcupadas(id);
        if (datos.capacidadMax() < ocupadas) {
            throw ApiException.conflicto("La capacidad no puede ser menor que los " + ocupadas
                    + " animales que hay en el refugio (RN-06)");
        }
        mapper.copiar(datos, refugio);
        return mapper.aRespuesta(repositorio.save(refugio));
    }

    @Transactional
    public RefugioResponse verificar(Integer id) {
        Refugio refugio = buscar(id);
        refugio.setVerificado(true);
        cambiarRol(refugio, Rol.USUARIO, Rol.REFUGIO);
        return mapper.aRespuesta(repositorio.save(refugio));
    }

    @Transactional
    public RefugioResponse borrar(Integer id, UsuarioSesion sesion) {
        Refugio refugio = buscarParaGestionar(id, sesion);
        if (repositorio.tieneAnimales(id)) {
            throw ApiException.conflicto("No se puede borrar: el refugio tiene animales registrados");
        }
        if (reportes.existsByRefugioIdAndEstadoIn(id, EstadoReporte.ABIERTOS)) {
            throw ApiException.conflicto("No se puede borrar: el refugio tiene reportes abiertos asignados");
        }
        cambiarRol(refugio, Rol.REFUGIO, Rol.USUARIO);
        repositorio.delete(refugio);
        return mapper.aRespuesta(refugio);
    }

    private void cambiarRol(Refugio refugio, Rol de, Rol a) {
        usuarios.findById(refugio.getIdUsuario())
                .filter(gestor -> gestor.getRol() == de)
                .ifPresent(gestor -> gestor.setRol(a));
    }

    private void comprobarCif(String cif, Integer idPropio) {
        repositorio.findByCif(cif.toUpperCase(Locale.ROOT))
                .filter(otro -> !otro.getId().equals(idPropio))
                .ifPresent(otro -> {
                    throw ApiException.conflicto("Ya existe un refugio con ese CIF");
                });
    }

    private Refugio buscarParaGestionar(Integer id, UsuarioSesion sesion) {
        Refugio refugio = buscar(id);
        if (!sesion.esAdminOEs(refugio.getIdUsuario())) {
            throw ApiException.sinPermiso();
        }
        return refugio;
    }

    private Refugio buscar(Integer id) {
        return repositorio.findById(id)
                .orElseThrow(() -> ApiException.noEncontrado("Refugio no encontrado"));
    }
}
