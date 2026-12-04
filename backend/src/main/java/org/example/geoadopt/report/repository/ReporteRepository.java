package org.example.geoadopt.report.repository;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.example.geoadopt.report.entity.EstadoReporte;
import org.example.geoadopt.report.entity.Reporte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReporteRepository extends JpaRepository<Reporte, Integer> {
    List<Reporte> findAllByOrderByIdAsc();

    List<Reporte> findByEstadoOrderByIdAsc(EstadoReporte estado);

    List<Reporte> findByIdUsuarioOrderByIdAsc(Integer idUsuario);

    List<Reporte> findByIdUsuarioAndEstadoOrderByIdAsc(Integer idUsuario, EstadoReporte estado);

    long countByIdUsuarioAndEstadoIn(Integer idUsuario, Collection<EstadoReporte> estados);

    @Query(value = "SELECT EXISTS (SELECT 1 FROM usuario WHERE id_usuario = :id)", nativeQuery = true)
    boolean existeUsuario(@Param("id") Integer idUsuario);

    @Query(value = """
            SELECT r.id_refugio
            FROM refugio r
            WHERE r.verificado = TRUE
              AND r.capacidad_max > (SELECT COUNT(*)
                                     FROM animal a
                                     WHERE a.id_refugio = r.id_refugio
                                       AND a.estado <> 'ADOPTADO')
            ORDER BY 6371 * 2 * ASIN(SQRT(
                       POWER(SIN(RADIANS(r.latitud - :lat) / 2), 2)
                     + COS(RADIANS(:lat)) * COS(RADIANS(r.latitud))
                     * POWER(SIN(RADIANS(r.longitud - :lng) / 2), 2)))
            LIMIT 1
            """, nativeQuery = true)
    Optional<Integer> buscarRefugioMasCercanoConPlazas(@Param("lat") BigDecimal latitud,
                                                       @Param("lng") BigDecimal longitud);
}
