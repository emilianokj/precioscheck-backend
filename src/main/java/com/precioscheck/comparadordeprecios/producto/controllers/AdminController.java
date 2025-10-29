package com.precioscheck.comparadordeprecios.producto.controllers;

import com.precioscheck.comparadordeprecios.producto.services.ProductoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    
    private final ProductoService productoService;

    public AdminController(ProductoService productoService) {
        this.productoService = productoService;
    }
    
    // carga de productos
    @PostMapping("/sincronizar")
    public ResponseEntity<String> sincronizarPreciosMasiva() {
        productoService.cargarProductosMasivamente("Disco");
        productoService.cargarProductosMasivamente("Carrefour");
        return ResponseEntity.ok("Sincronización MASIVA de productos y precios iniciada en segundo plano para Carrefour y Disco.");
    } 
    
}
