package org.app.spacepassport.service;

import org.app.spacepassport.model.Estrella;

import java.util.List;

public interface EstrellaService {

    List<Estrella> obtenerTodas();

    Estrella obtenerPorId(Long id);

    Estrella crear(Estrella estrella);

    Estrella actualizar(Long id, Estrella datos);

    void eliminar(Long id);
}
