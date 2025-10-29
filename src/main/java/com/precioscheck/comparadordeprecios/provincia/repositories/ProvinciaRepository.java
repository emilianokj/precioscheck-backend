package com.precioscheck.comparadordeprecios.provincia.repositories;

import com.precioscheck.comparadordeprecios.provincia.models.Provincia;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProvinciaRepository extends JpaRepository<Provincia, Long> {
    Optional<Provincia> findByNombre(String nombre); 
}
