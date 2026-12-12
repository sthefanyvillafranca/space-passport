package org.app.spacepassport.config;

import org.app.spacepassport.ficha.ModeloMasaRadio;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracionPrediccion {

    // Se entrena una sola vez al arrancar (1.800 planetas, unos milisegundos) y luego solo se consulta
    @Bean
    public ModeloMasaRadio modeloMasaRadio() {
        return ModeloMasaRadio.desdeDatosNasa();
    }
}
