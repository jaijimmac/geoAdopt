package org.example.geoadopt.report.mapper;

import org.example.geoadopt.report.dto.ReporteRequest;
import org.example.geoadopt.report.dto.ReporteResponse;
import org.example.geoadopt.report.dto.ReporteUpdateRequest;
import org.example.geoadopt.report.entity.Foto;
import org.example.geoadopt.report.entity.Reporte;
import org.example.geoadopt.shelter.entity.Refugio;
import org.springframework.stereotype.Component;

@Component
public class ReporteMapper {
    public Reporte aEntidad(ReporteRequest datos, Integer idUsuario) {
        Reporte reporte = new Reporte();
        reporte.setIdUsuario(idUsuario);
        reporte.setEspecie(datos.especie().trim());
        reporte.setDescripcion(limpiar(datos.descripcion()));
        reporte.setLatitud(datos.latitud());
        reporte.setLongitud(datos.longitud());
        if (datos.fotos() != null) {
            datos.fotos().forEach(url -> reporte.anadirFoto(url.trim()));
        }
        return reporte;
    }

    public void actualizar(Reporte reporte, ReporteUpdateRequest datos) {
        reporte.setEspecie(datos.especie().trim());
        reporte.setDescripcion(limpiar(datos.descripcion()));
    }

    public ReporteResponse aRespuesta(Reporte reporte) {
        Refugio refugio = reporte.getRefugio();
        return new ReporteResponse(
                reporte.getId(),
                reporte.getIdUsuario(),
                refugio == null ? null : refugio.getId(),
                refugio == null ? null : refugio.getNombre(),
                reporte.getEspecie(),
                reporte.getDescripcion(),
                reporte.getLatitud(),
                reporte.getLongitud(),
                reporte.getEstado().texto(),
                reporte.getFecha(),
                reporte.getFotos().stream().map(Foto::getUrl).toList()
        );
    }

    private static String limpiar(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }
}
