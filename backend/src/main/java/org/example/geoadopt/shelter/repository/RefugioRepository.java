package org.example.geoadopt.shelter.repository;

import java.util.List;
import java.util.Optional;

import org.example.geoadopt.shelter.entity.Refugio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RefugioRepository extends JpaRepository<Refugio, Integer> {
    List<Refugio> findAllByOrderByIdAsc();

    List<Refugio> findByVerificadoOrderByIdAsc(boolean verificado);

    Optional<Refugio> findByIdUsuario(Integer idUsuario);

    boolean existsByIdUsuario(Integer idUsuario);

    Optional<Refugio> findByCif(String cif);

    @Query(value = "SELECT EXISTS (SELECT 1 FROM animal WHERE id_refugio = :id)", nativeQuery = true)
    boolean tieneAnimales(@Param("id") Integer idRefugio);

    @Query(value = "SELECT COUNT(*) FROM animal WHERE id_refugio = :id AND estado <> 'ADOPTADO'", nativeQuery = true)
    long contarPlazasOcupadas(@Param("id") Integer idRefugio);
}
