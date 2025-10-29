package com.precioscheck.comparadordeprecios.precio.repositories;

import com.precioscheck.comparadordeprecios.precio.models.Precio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PrecioRepository extends JpaRepository<Precio, Long>{
    
}
