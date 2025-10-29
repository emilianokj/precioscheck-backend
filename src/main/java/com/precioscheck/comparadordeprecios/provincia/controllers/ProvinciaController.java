package com.precioscheck.comparadordeprecios.provincia.controllers;

import com.precioscheck.comparadordeprecios.provincia.models.Provincia;
import com.precioscheck.comparadordeprecios.provincia.models.ProvinciaResponseDTO;
import com.precioscheck.comparadordeprecios.provincia.services.ProvinciaService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/provincia")
public class ProvinciaController {
    
    private final ProvinciaService provinciaService;

    public ProvinciaController(ProvinciaService provinciaService) {
        this.provinciaService = provinciaService;
    }

    @GetMapping()
    public List<ProvinciaResponseDTO> obtenerProvincias(){
        List<Provincia> provincias = provinciaService.obtenerProvincias();
        
        //Transforma la lista de Entidades a una lista de DTOs de respuesta.
        return provincias.stream() // // Inicia el flujo de datos para procesar la lista.
            // Transforma: Convierte cada objeto Provincia en un nuevo ProvinciaResponseDTO
            // usando el constructor del DTO.
            .map(ProvinciaResponseDTO::new)
            // Finaliza: Junta todos los DTOs transformados en una nueva lista (List<ProvinciaResponseDTO>).
            .collect(Collectors.toList());
    }
    @PostMapping("/sincronizar")
    public List<Provincia> sincronizarProvincias(){
        return provinciaService.guardarProvincias();
    }
    
    
}
