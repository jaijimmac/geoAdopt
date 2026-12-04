package org.example.geoadopt.report.repository;

import java.util.List;

import org.example.geoadopt.report.entity.EstadoReporte;
import org.example.geoadopt.report.entity.Reporte;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReporteRepository extends JpaRepository<Reporte, Integer> {
    List<Reporte> findAllByOrderByIdAsc();

    List<Reporte> findByEstadoOrderByIdAsc(EstadoReporte estado);

    List<Reporte> findByIdUsuarioOrderByIdAsc(Integer idUsuario);

    List<Reporte> findByIdUsuarioAndEstadoOrderByIdAsc(Integer idUsuario, EstadoReporte estado);
}
