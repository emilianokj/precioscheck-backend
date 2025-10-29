package com.precioscheck.comparadordeprecios.provincia.models;

public class ProvinciaResponseDTO {
    
    private final String codigoExterno;
    private final String nombre;

    // Constructor que recibe la entidad para facilitar el mapeo
    public ProvinciaResponseDTO(Provincia provincia) {
        this.codigoExterno = provincia.getCodigoExterno();
        this.nombre = provincia.getNombre();
    }
    
    // Getters
    public String getCodigoExterno() {
        return codigoExterno;
    }

    public String getNombre() {
        return nombre;
    }

}