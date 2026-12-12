package org.app.spacepassport.nasa;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// PlanetaNasa tiene dos constructores: Jackson tiene que usar el de todos los campos, con los límites
class PlanetaNasaJsonTest {

    private final JsonMapper json = JsonMapper.builder().build();

    @Test
    void leeLosLimitesDeUnaFilaRealDeLaNasa() {
        // Kepler-22 b en pscomppars, con format=json (12 dic 2026)
        String fila = """
                {"pl_name":"Kepler-22 b","hostname":"Kepler-22","pl_rade":2.1,"pl_bmasse":9.1,
                 "pl_bmassprov":"Mass","pl_bmasselim":1,"pl_radelim":0,
                 "pl_rade_reflink":"<a refstr=BONOMO_ET_AL_2023 target=ref>Bonomo et al. 2023</a>"}""";

        PlanetaNasa kepler22b = json.readValue(fila, PlanetaNasa.class);

        assertEquals(1, kepler22b.limiteMasa());
        assertEquals(0, kepler22b.limiteRadio());
        assertTrue(kepler22b.masaMaxima());
        assertFalse(kepler22b.radioEstimado());
    }

    @Test
    void sinLasColumnasDeLimitesLosLimitesLleganComoNull() {
        PlanetaNasa planeta = json.readValue("{\"pl_name\":\"Kepler-22 b\",\"pl_bmassprov\":\"Mass\"}", PlanetaNasa.class);

        assertNull(planeta.limiteMasa());
        assertFalse(planeta.masaEstimada());
    }
}
