package com.precioscheck.comparadordeprecios.supermercado.models;

import com.precioscheck.comparadordeprecios.precio.models.Precio;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "supermercado")
public class Supermercado {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombre;
    // Puntero o referencia, no va a crearse el campo precios en la BD.. solo le dice a JPA que solo la usa para navegar.
    @OneToMany(mappedBy = "supermercado", cascade = CascadeType.ALL)
    private List<Precio> precios = new ArrayList<>(); 
    
    public Supermercado() {
    }

    public Supermercado(Long id, String nombre, List<Precio> precios) {
        this.id = id;
        this.nombre = nombre;
        this.precios = precios;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public List<Precio> getPrecios() {
        return precios;
    }

    public void setPrecios(List<Precio> precios) {
        this.precios = precios;
    }
    
}