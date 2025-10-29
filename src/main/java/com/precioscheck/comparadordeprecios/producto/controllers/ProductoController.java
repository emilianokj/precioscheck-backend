package com.precioscheck.comparadordeprecios.producto.controllers;

import com.precioscheck.comparadordeprecios.producto.dtos.ProductoBusquedaDTO;
import com.precioscheck.comparadordeprecios.producto.services.ProductoService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/producto")
public class ProductoController {
    
    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }
    
    @GetMapping("/autocompletar")
    public ResponseEntity<List<ProductoBusquedaDTO>> buscarProductos(@RequestParam("q") String consulta) { // Recibe el texto de búsqueda
                                                                                   //q = query
        List<ProductoBusquedaDTO> sugerencias = productoService.buscarSugerencias(consulta);

        // lista vacía si no hay resultados.
        return ResponseEntity.ok(sugerencias);
    }
      
}
