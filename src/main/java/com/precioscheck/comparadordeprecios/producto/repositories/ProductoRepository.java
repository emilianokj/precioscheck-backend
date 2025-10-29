package com.precioscheck.comparadordeprecios.producto.repositories;

import com.precioscheck.comparadordeprecios.producto.models.Producto;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    @Query("SELECT p FROM Producto p JOIN FETCH p.precios pr JOIN FETCH pr.supermercado s WHERE p.codigoBarra = :codigoBarra")
    Optional<Producto> findByCodigoBarra(@Param("codigoBarra") String codigoBarra);
    
    // Busca en la columna 'nombre' ignorando mayúsculas/minúsculas.
    // JPA genera automáticamente: WHERE nombre LIKE '%consulta%' con limit 25
    List<Producto> findTop25ByNombreContainingIgnoreCase(String trim);
    @Query("SELECT p FROM Producto p LEFT JOIN FETCH p.precios WHERE p.nombre LIKE :q")
    List<Producto> findByNombreContainingIgnoreCase(@Param("q") String nombre);
}
