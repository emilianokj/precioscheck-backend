package com.precioscheck.comparadordeprecios.supermercado.services;

import com.precioscheck.comparadordeprecios.supermercado.dtos.SupermercadoDTO;
import com.precioscheck.comparadordeprecios.supermercado.models.Supermercado;
import com.precioscheck.comparadordeprecios.supermercado.repositories.SupermercadoRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class SupermercadoService {
    
    private final SupermercadoRepository supermercadoRepository;

    public SupermercadoService(SupermercadoRepository supermercadoRepository) {
        this.supermercadoRepository = supermercadoRepository;
    }
    
    public void precargarSupermercado(){
        if (supermercadoRepository.count() == 0){
            Supermercado carrefour = new Supermercado();
            carrefour.setNombre("Carrefour");
            
            Supermercado disco = new Supermercado();
            disco.setNombre("Disco");
            
            List<Supermercado> supermercado = new ArrayList<>();
            supermercado.add(disco);
            supermercado.add(carrefour);
            
            supermercadoRepository.saveAll(supermercado);
        }
        
    }
    
    public List<SupermercadoDTO> obtenerSupermercadosDTO(){
        // Obtenemos las Entidades (Objetos JPA de la DB)
        List<Supermercado> entidades = supermercadoRepository.findAll();
        
        // Mapeamos (convertimos) la lista de Entidades a una lista de DTOs
        return entidades.stream()
            // Por cada Entidad 'supermercado', creamos un nuevo DTO
            // Encadenamiento de métodos
            .map(supermercado -> new SupermercadoDTO(supermercado.getId(), supermercado.getNombre()))
            // Recolectamos los DTOs en una lista final
            .collect(Collectors.toList());
        // todo actua como una sola linea y el return se hace cuando termina collect
    } 
    
    public List<Supermercado> obtenerSupermercados(){
        return supermercadoRepository.findAll();
    }
}
