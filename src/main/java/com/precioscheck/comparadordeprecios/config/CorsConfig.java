package com.precioscheck.comparadordeprecios.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // PERMITE a tu frontend (el origen) acceder a los endpoints bajo /api/
        registry.addMapping("/api/**") 
                .allowedOrigins("https://emilianokj.github.io") 
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }
}