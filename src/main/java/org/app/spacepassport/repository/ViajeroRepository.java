package org.app.spacepassport.repository;

import org.app.spacepassport.model.Viajero;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ViajeroRepository extends JpaRepository<Viajero, Long> {

    List<Viajero> findAllByOrderByNombreAsc();
}
