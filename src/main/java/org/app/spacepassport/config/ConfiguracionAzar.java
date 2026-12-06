package org.app.spacepassport.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Random;
import java.util.random.RandomGenerator;

// El sorteo de planetas usa este generador para poder fijar el resultado en las pruebas
@Configuration
public class ConfiguracionAzar {

    // Random admite varias peticiones a la vez; otros generadores de RandomGenerator no
    @Bean
    public RandomGenerator generadorAleatorio() {
        return new Random();
    }
}
