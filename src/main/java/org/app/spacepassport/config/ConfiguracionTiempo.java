package org.app.spacepassport.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

// "Hoy" se obtiene de este reloj para poder fijar la fecha en las pruebas
@Configuration
public class ConfiguracionTiempo {

    @Bean
    public Clock reloj() {
        return Clock.systemDefaultZone();
    }
}
