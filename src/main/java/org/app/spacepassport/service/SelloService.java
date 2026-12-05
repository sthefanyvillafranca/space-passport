package org.app.spacepassport.service;

import org.app.spacepassport.model.Sello;

public interface SelloService {

    Sello sellar(Long viajeroId, Long planetaId);

    void eliminar(Long viajeroId, Long selloId);
}
