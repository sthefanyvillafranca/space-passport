package org.app.spacepassport.service;

import org.app.spacepassport.model.Planeta;

public interface ImportacionNasaService {

    Planeta importar(String nombre);

    // Completa con la NASA los planetas del catálogo que no saben si su masa o su radio son una medida, un mínimo
    // o un límite. Devuelve cuántos ha completado
    int completarProcedencias();
}
