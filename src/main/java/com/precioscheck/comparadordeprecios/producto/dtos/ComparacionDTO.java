package com.precioscheck.comparadordeprecios.producto.dtos;

import java.util.List;

public class ComparacionDTO {
    private Long idProducto;
    private String nombreProducto;
    private String marca;
    private String urlImagen; 
    
    // Lista de precios por supermercado para este producto
    private List<DetallePrecioDTO> precios;

    public Long getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Long idProducto) {
        this.idProducto = idProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getUrlImagen() {
        return urlImagen;
    }

    public void setUrlImagen(String urlImagen) {
        this.urlImagen = urlImagen;
    }

    public List<DetallePrecioDTO> getPrecios() {
        return precios;
    }

    public void setPrecios(List<DetallePrecioDTO> precios) {
        this.precios = precios;
    }
    
    
}
