package org.app.spacepassport.repository;

import org.app.spacepassport.model.Planeta;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlanetaRepository extends JpaRepository<Planeta, Long> {

    Optional<Planeta> findByNombreIgnoreCase(String nombre);

    // Trae la estrella en la misma consulta para no lanzar una consulta por planeta
    @EntityGraph(attributePaths = "estrella")
    List<Planeta> findAllByOrderByNombreAsc();

    @EntityGraph(attributePaths = "estrella")
    List<Planeta> findAllByEstrellaIdOrderByNombreAsc(Long estrellaId);

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

    boolean existsByEstrellaId(Long estrellaId);
}
