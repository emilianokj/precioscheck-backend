package com.precioscheck.comparadordeprecios.provincia.services;

import com.precioscheck.comparadordeprecios.provincia.models.Provincia;
import com.precioscheck.comparadordeprecios.provincia.repositories.ProvinciaRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProvinciaService {
    
    
    private final GeorefService georefService;
    private final ProvinciaRepository provinciaRepository;

    public ProvinciaService(GeorefService georefService, ProvinciaRepository provinciaRepository) {
        this.georefService = georefService;
        this.provinciaRepository = provinciaRepository;
    }
    
    @Transactional // funciona así: si falla en la carga ej: provincia 12, hace un rollback y deja la BD como estaba
    public List<Provincia> guardarProvincias(){
        // Si ya existen provincias, simplemente las devuelve
        if (provinciaRepository.count() > 0) {
            System.out.println("Provincias ya sincronizadas. Evitando llamada a la API.");
            return provinciaRepository.findAll();
        }
    
        // Si la tabla está vacía, sincroniza
        List<Provincia> guardarProvincias = georefService.obtenerProvinciasApi();
        return provinciaRepository.saveAll(guardarProvincias);
        
    }
    //no poner transactional en métodos de solo lectura
    public List<Provincia> obtenerProvincias(){
        return provinciaRepository.findAll();
    }
   
}
