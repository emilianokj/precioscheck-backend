package com.precioscheck.comparadordeprecios.supermercado.repositories;

import com.precioscheck.comparadordeprecios.supermercado.models.Supermercado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SupermercadoRepository extends JpaRepository<Supermercado, Long> {
    Supermercado findByNombre(String nombreSupermercado); 
}
