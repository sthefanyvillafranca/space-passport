package org.app.spacepassport.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

// EnableCaching activa los @Cacheable de CatalogoNasa
@Configuration
@EnableCaching
public class ConfiguracionNasa {

    // Sin límites de tiempo, una NASA lenta dejaría la petición del usuario colgada
    @Bean
    public RestClient clienteHttpNasa(@Value("${nasa.tap.url}") String url) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofSeconds(10));
        fabrica.setReadTimeout(Duration.ofSeconds(30));
        return RestClient.builder()
                .baseUrl(url)
                .requestFactory(fabrica)
                .build();
    }
}
