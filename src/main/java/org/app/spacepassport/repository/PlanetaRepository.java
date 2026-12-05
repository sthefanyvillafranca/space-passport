package org.app.spacepassport.repository;

import org.app.spacepassport.model.Planeta;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlanetaRepository extends JpaRepository<Planeta, Long> {

    // Trae la estrella en la misma consulta para no lanzar una consulta por planeta
    @EntityGraph(attributePaths = "estrella")
    List<Planeta> findAllByOrderByNombreAsc();

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

    boolean existsByEstrellaId(Long estrellaId);
}
