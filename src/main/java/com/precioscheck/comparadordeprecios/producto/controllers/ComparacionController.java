package com.precioscheck.comparadordeprecios.producto.controllers;

import com.precioscheck.comparadordeprecios.producto.dtos.ComparacionDTO;
import com.precioscheck.comparadordeprecios.producto.services.ProductoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/comparacion")
public class ComparacionController {
    
    private final ProductoService productoService;

    public ComparacionController(ProductoService productoService) {
        this.productoService = productoService;
    }
    
//    @GetMapping("/{codigoBarra}")
//    public ResponseEntity<ComparacionDTO> compararProductoPorCodigo(@PathVariable String codigoBarra) {
//
//        ComparacionDTO resultado = productoService.compararProductoPorCodigo(codigoBarra);
//
//        if (resultado == null) {
//            return ResponseEntity.notFound().build();
//        }
//
//        return ResponseEntity.ok(resultado);
//    }
    
    @GetMapping("/nombre")
    public ResponseEntity<ComparacionDTO> compararProductoPorNombre(@RequestParam String nombre) {
        
        // Llama a la lógica de servicio que agrupa los precios de todos los supermercados
        ComparacionDTO resultado = productoService.compararProductoPorNombreAgrupado(nombre);

        if (resultado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(resultado);
    }
    
}
