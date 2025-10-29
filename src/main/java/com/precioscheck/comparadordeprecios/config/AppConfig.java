package com.precioscheck.comparadordeprecios.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AppConfig {
    @Bean
    public RestTemplate restTemplate(){
        HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory();
        
        // Timeout de conexión (tiempo para establecer la conexión)
        requestFactory.setConnectTimeout(5000); // 5 segundos
        
        // Timeout de lectura (tiempo para recibir datos una vez conectado)
        requestFactory.setReadTimeout(5000); // 5 segundos
        
        return new RestTemplate(requestFactory);
    }
    
}
