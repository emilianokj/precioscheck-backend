package com.precioscheck.comparadordeprecios.producto.dtos;

public class ProductoBusquedaDTO {
    private String nombreCompleto; 
    private String codigoBarra;

    public ProductoBusquedaDTO(String nombreCompleto, String codigoBarra) {
        this.nombreCompleto = nombreCompleto;
        this.codigoBarra = codigoBarra;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getCodigoBarra() {
        return codigoBarra;
    }

    public void setCodigoBarra(String codigoBarra) {
        this.codigoBarra = codigoBarra;
    }
    
    
}
