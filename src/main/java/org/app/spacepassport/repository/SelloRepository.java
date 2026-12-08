package org.app.spacepassport.repository;

import org.app.spacepassport.model.Sello;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SelloRepository extends JpaRepository<Sello, Long> {

    // En orden de sellado: es el orden del viaje con escalas.
    // Trae el planeta y su estrella en la misma consulta
    @EntityGraph(attributePaths = {"planeta", "planeta.estrella"})
    List<Sello> findByViajeroIdOrderByFechaAscIdAsc(Long viajeroId);

    Optional<Sello> findByIdAndViajeroId(Long id, Long viajeroId);

    boolean existsByViajeroIdAndPlanetaId(Long viajeroId, Long planetaId);

    boolean existsByViajeroId(Long viajeroId);

    void deleteByViajeroId(Long viajeroId);

    boolean existsByPlanetaId(Long planetaId);
}
