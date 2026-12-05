package org.app.spacepassport.service;

import org.app.spacepassport.nasa.Descubrimientos;
import org.app.spacepassport.nasa.ResultadoNasa;

import java.util.List;

public interface BusquedaNasaService {

    List<ResultadoNasa> buscar(String texto);

    ResultadoNasa aleatorio();

    Descubrimientos descubiertosEn(int anio);
}
