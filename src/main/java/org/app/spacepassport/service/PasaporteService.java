package org.app.spacepassport.service;

import org.app.spacepassport.pasaporte.Pasaporte;
import org.app.spacepassport.pasaporte.VistaPrevia;
import org.app.spacepassport.ruta.Ruta;


public interface PasaporteService {

    Pasaporte obtener(Long viajeroId);

    VistaPrevia vistaPrevia(Long viajeroId, Long planetaId);

    Ruta obtenerRuta(Long viajeroId);

}
