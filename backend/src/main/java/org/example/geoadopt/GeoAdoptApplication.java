package org.example.geoadopt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del backend de GeoAdopt.
 *
 * Está en el paquete raíz org.example.geoadopt para que Spring encuentre
 * todos los módulos (user, shelter, report, animal, adoptionrequest, common).
 */
@SpringBootApplication
public class GeoAdoptApplication {

    public static void main(String[] args) {
        SpringApplication.run(GeoAdoptApplication.class, args);
    }
}
