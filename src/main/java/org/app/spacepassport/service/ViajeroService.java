package org.app.spacepassport.service;

import org.app.spacepassport.model.Viajero;

import java.time.LocalDate;
import java.util.List;

public interface ViajeroService {

    List<Viajero> obtenerTodos();

    Viajero obtenerPorId(Long id);

    Viajero crear(String nombre, LocalDate fechaNacimiento, double peso);

    Viajero actualizar(Long id, String nombre, LocalDate fechaNacimiento, double peso);

    void eliminar(Long id);
}
