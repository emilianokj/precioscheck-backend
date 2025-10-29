package com.precioscheck.comparadordeprecios.precio.services;

import com.precioscheck.comparadordeprecios.precio.models.Precio;
import com.precioscheck.comparadordeprecios.precio.repositories.PrecioRepository;
import com.precioscheck.comparadordeprecios.producto.models.Producto;
import com.precioscheck.comparadordeprecios.supermercado.models.Supermercado;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PrecioService {

    private final PrecioRepository precioRepository;

    public PrecioService(PrecioRepository precioRepository) {
        this.precioRepository = precioRepository;
    }

    // Crea y guarda un nuevo registro de precio para un producto y supermercado específicos.
    @Transactional
    public void guardarNuevoPrecio(Producto producto, Supermercado supermercado, Double precioValor) {
        
        if (precioValor == null || precioValor <= 0) {
            System.err.println("Advertencia: Precio no válido. No guardado.");
            return;
        }
        
        // Convertimos el Double a String.
        String precioString = String.valueOf(precioValor);
        // Creamos el BigDecimal a partir del String para evitar problemas de precisión binaria.
        BigDecimal precioBigDecimal = new BigDecimal(precioString);
        
        Precio nuevoPrecio = new Precio();
        
        // Asignación de Claves Foráneas (FK)
        nuevoPrecio.setProducto(producto);
        nuevoPrecio.setSupermercado(supermercado);
        
        // Asignación de Datos Transaccionales
        nuevoPrecio.setPrecio(precioBigDecimal);
        // La fecha se registra automáticamente al guardar el precio.
        nuevoPrecio.setFechaActualizacion(LocalDateTime.now()); 
        
        precioRepository.save(nuevoPrecio);
    }

    public Precio crearEntidadPrecio(Producto producto, Supermercado supermercado, Double precioValor) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public void guardarTodos(List<Precio> preciosNuevos) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}