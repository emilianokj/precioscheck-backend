package com.precioscheck.comparadordeprecios.precio.models;

import com.precioscheck.comparadordeprecios.producto.models.Producto;
import com.precioscheck.comparadordeprecios.supermercado.models.Supermercado;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "precio")
public class Precio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal precio;
    @Column(name = "fecha_actualizacion", columnDefinition = "DATETIME")
    private LocalDateTime fechaActualizacion;
    @ManyToOne
    @JoinColumn(name = "fk_producto") // Le dice a hibernate cómo se llamará la columna de la clave foránea en la tabla de la entidad actual
    private Producto producto;
    @ManyToOne
    @JoinColumn(name = "fk_supermercado")
    private Supermercado supermercado;

    public Precio() {
    }

    public Precio(Long id, BigDecimal precio, LocalDateTime fechaActualizacion, Producto producto, Supermercado supermercado) {
        this.id = id;
        this.precio = precio;
        this.fechaActualizacion = fechaActualizacion;
        this.producto = producto;
        this.supermercado = supermercado;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public Supermercado getSupermercado() {
        return supermercado;
    }

    public void setSupermercado(Supermercado supermercado) {
        this.supermercado = supermercado;
    }  
   
}
