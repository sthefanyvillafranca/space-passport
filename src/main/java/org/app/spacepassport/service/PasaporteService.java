package org.app.spacepassport.service;

import org.app.spacepassport.model.Viajero;
import org.app.spacepassport.pasaporte.Pasaporte;
import org.app.spacepassport.pasaporte.VistaPrevia;
import org.app.spacepassport.ruta.Ruta;

import java.time.LocalDate;
import java.util.List;

public interface PasaporteService {

    Pasaporte obtener(Long viajeroId);

    VistaPrevia vistaPrevia(Long viajeroId, Long planetaId);

    Ruta obtenerRuta(Long viajeroId);

    // Versión de prueba del alta de viajero hasta que exista ViajeroService (parte de Virginia)
    Viajero emitir(String nombre, LocalDate fechaNacimiento, double peso);

    List<Viajero> obtenerTitulares();
}
