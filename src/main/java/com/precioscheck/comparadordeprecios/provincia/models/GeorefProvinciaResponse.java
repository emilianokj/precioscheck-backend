package com.precioscheck.comparadordeprecios.provincia.models;

import java.util.List;

// clase envoltorio para recibir el JSON de provincias
public class GeorefProvinciaResponse {
    
    private List<Provincia> provincias;

    public List<Provincia> getProvincias() {
        return provincias;
    }

    public void setProvincias(List<Provincia> provincias) {
        this.provincias = provincias;
    }
    
    
}
