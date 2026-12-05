package org.app.spacepassport.repository;

import org.app.spacepassport.model.Sello;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SelloRepository extends JpaRepository<Sello, Long> {

    // Trae el planeta y su estrella en la misma consulta
    @EntityGraph(attributePaths = {"planeta", "planeta.estrella"})
    List<Sello> findByViajeroIdOrderByFechaDescIdDesc(Long viajeroId);

    // En orden de sellado: es el orden del viaje con escalas
    @EntityGraph(attributePaths = {"planeta", "planeta.estrella"})
    List<Sello> findByViajeroIdOrderByFechaAscIdAsc(Long viajeroId);

    Optional<Sello> findByIdAndViajeroId(Long id, Long viajeroId);

    boolean existsByViajeroIdAndPlanetaId(Long viajeroId, Long planetaId);

    boolean existsByPlanetaId(Long planetaId);
}
