package org.app.spacepassport.nasa;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Un contexto de Spring mínimo: sin él, @Cacheable no hace nada y no se puede comprobar
@SpringJUnitConfig
class CatalogoNasaTest {

    private static final PlanetaNasa TRAPPIST_1_E = new PlanetaNasa(
            "TRAPPIST-1 e", "TRAPPIST-1", null, null, null, null, null, 12.43, null, null, 2017, null, null, null, null);

    @Configuration
    @EnableCaching
    @Import(CatalogoNasa.class)
    static class Configuracion {

        @Bean
        CacheManager cacheManager() {
            return new ConcurrentMapCacheManager();
        }
    }

    @MockitoBean
    private ClienteNasa clienteNasa;

    @Autowired
    private CatalogoNasa catalogoNasa;

    @Autowired
    private CacheManager cacheManager;

    // El contexto se reutiliza entre pruebas: cada una empieza con las cachés vacías
    @BeforeEach
    void vaciarCaches() {
        cacheManager.getCacheNames().forEach(nombre -> cacheManager.getCache(nombre).clear());
    }

    @Test
    void laListaParaSortearSePideALaNasaUnaSolaVez() {
        when(clienteNasa.consultar(anyString())).thenReturn(List.of(TRAPPIST_1_E));

        catalogoNasa.conFichaCompleta();
        catalogoNasa.conFichaCompleta();

        verify(clienteNasa, times(1)).consultar(anyString());
    }

    @Test
    void unaListaVaciaNoSeGuardaYSeVuelveAPedir() {
        when(clienteNasa.consultar(anyString())).thenReturn(List.of());

        catalogoNasa.conFichaCompleta();
        catalogoNasa.conFichaCompleta();

        verify(clienteNasa, times(2)).consultar(anyString());
    }

    @Test
    void cadaAnioSeGuardaPorSeparado() {
        when(clienteNasa.consultar(anyString())).thenReturn(List.of(TRAPPIST_1_E));

        catalogoNasa.descubiertosEn(2017);
        catalogoNasa.descubiertosEn(2017);
        catalogoNasa.descubiertosEn(2016);

        verify(clienteNasa, times(2)).consultar(anyString());
    }
}
