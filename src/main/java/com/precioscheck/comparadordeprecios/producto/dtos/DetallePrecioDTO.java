package com.precioscheck.comparadordeprecios.producto.dtos;

import java.math.BigDecimal;

public class DetallePrecioDTO {
    private String nombreSupermercado;
    private BigDecimal precio;
    private Long supermercadoId;
    private String urlProductoSupermercado;

    public String getNombreSupermercado() {
        return nombreSupermercado;
    }

    public void setNombreSupermercado(String nombreSupermercado) {
        this.nombreSupermercado = nombreSupermercado;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public Long getSupermercadoId() {
        return supermercadoId;
    }

    public void setSupermercadoId(Long supermercadoId) {
        this.supermercadoId = supermercadoId;
    }

    public String getUrlProductoSupermercado() {
        return urlProductoSupermercado;
    }

    public void setUrlProductoSupermercado(String urlProductoSupermercado) {
        this.urlProductoSupermercado = urlProductoSupermercado;
    }
}
