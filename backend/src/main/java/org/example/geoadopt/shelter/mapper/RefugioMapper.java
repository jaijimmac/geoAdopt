package org.example.geoadopt.shelter.mapper;

import java.util.Locale;

import org.example.geoadopt.shelter.dto.RefugioRequest;
import org.example.geoadopt.shelter.dto.RefugioResponse;
import org.example.geoadopt.shelter.entity.Refugio;
import org.springframework.stereotype.Component;

@Component
public class RefugioMapper {
    public void copiar(RefugioRequest datos, Refugio refugio) {
        refugio.setNombre(datos.nombre().trim());
        refugio.setCif(datos.cif().toUpperCase(Locale.ROOT));
        refugio.setDireccion(datos.direccion().trim());
        refugio.setLatitud(datos.latitud());
        refugio.setLongitud(datos.longitud());
        refugio.setCapacidadMax(datos.capacidadMax());
    }

    public RefugioResponse aRespuesta(Refugio refugio) {
        return new RefugioResponse(
                refugio.getId(),
                refugio.getNombre(),
                refugio.getCif(),
                refugio.getDireccion(),
                refugio.getLatitud(),
                refugio.getLongitud(),
                refugio.getCapacidadMax(),
                refugio.isVerificado()
        );
    }
}
