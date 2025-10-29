package com.precioscheck.comparadordeprecios.producto.models;

import com.precioscheck.comparadordeprecios.precio.models.Precio;
import jakarta.persistence.*;
import java.util.List;


@Entity
@Table(name = "producto")
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "codigo_barra", unique = true, nullable = false, length = 14) 
    private String codigoBarra; // código de barras
    private String nombre;
    @Column(name = "url_imagen", length = 1024, nullable = false)
    private String imagenUrl; 
    private String marca;
    @Column(name = "url_prod_supermercado", length = 255, nullable = false)
    private String productoUrl;
    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, orphanRemoval = true) // un producto está relacionado con muchos supermercados.
    private List<Precio> precios;

    public Producto() {
    }

    public Producto(Long id, String codigoBarra, String nombre, String imagenUrl, String marca, String productoUrl, List<Precio> precios) {
        this.id = id;
        this.codigoBarra = codigoBarra;
        this.nombre = nombre;
        this.imagenUrl = imagenUrl;
        this.marca = marca;
        this.productoUrl = productoUrl;
        this.precios = precios;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigoBarra() {
        return codigoBarra;
    }

    public void setCodigoBarra(String codigoBarra) {
        this.codigoBarra = codigoBarra;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getProductoUrl() {
        return productoUrl;
    }

    public void setProductoUrl(String productoUrl) {
        this.productoUrl = productoUrl;
    }

    public List<Precio> getPrecios() {
        return precios;
    }

    public void setPrecios(List<Precio> precios) {
        this.precios = precios;
    }     
}
