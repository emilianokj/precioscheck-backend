package com.precioscheck.comparadordeprecios.provincia.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
@Table(name = "provincia")
public class Provincia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @JsonProperty("id") 
    @Column(name = "codigo_externo", unique = true, nullable = false, length = 4)
    private String codigoExterno;
    private String nombre;

    public Provincia() {
    }

    public Provincia(Long id, String codigoExterno, String nombre) {
        this.id = id;
        this.codigoExterno = codigoExterno;
        this.nombre = nombre;
    }
    @JsonIgnore 
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigoExterno() {
        return codigoExterno;
    }

    public void setCodigoExterno(String codigoExterno) {
        this.codigoExterno = codigoExterno;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

}
