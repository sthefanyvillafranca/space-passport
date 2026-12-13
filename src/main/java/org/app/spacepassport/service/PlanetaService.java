package org.app.spacepassport.service;

import org.app.spacepassport.model.Planeta;

import java.util.List;

public interface PlanetaService {

    List<Planeta> obtenerTodos();

    List<Planeta> obtenerConElSistemaSolarPrimero();

    List<Planeta> obtenerPorEstrella(Long estrellaId);

    List<Planeta> obtenerHabitables();

    Planeta obtenerPorId(Long id);

    Planeta crear(Planeta planeta, Long estrellaId);

    Planeta actualizar(Long id, Planeta datos, Long estrellaId);

    void eliminar(Long id);
}
