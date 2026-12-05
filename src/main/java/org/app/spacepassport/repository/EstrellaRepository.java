package org.app.spacepassport.repository;

import org.app.spacepassport.model.Estrella;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EstrellaRepository extends JpaRepository<Estrella, Long> {

    List<Estrella> findAllByOrderByNombreAsc();

    Optional<Estrella> findByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
