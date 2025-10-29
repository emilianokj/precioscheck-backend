package com.precioscheck.comparadordeprecios.provincia.services;

import com.precioscheck.comparadordeprecios.provincia.models.GeorefProvinciaResponse;
import com.precioscheck.comparadordeprecios.provincia.models.Provincia;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class GeorefService {
    
    @Value("${api.georef.url.provincias}")
    private String urlProvincias;
    
    private final RestTemplate restTemplate;

    public GeorefService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public List<Provincia> obtenerProvinciasApi(){
        GeorefProvinciaResponse response = restTemplate.getForObject(urlProvincias, GeorefProvinciaResponse.class);
        
        if (response != null && response.getProvincias() != null) {
            return response.getProvincias();
        }
        
        return List.of();
    }      
}
