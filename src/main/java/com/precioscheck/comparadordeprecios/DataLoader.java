package com.precioscheck.comparadordeprecios;

import com.precioscheck.comparadordeprecios.supermercado.services.SupermercadoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// DataLoader: Se encarga de ejecutar tareas al inicio de la aplicación, como la precarga de datos esenciales (hardcodeados).

@Component
public class DataLoader implements CommandLineRunner {
    // Este método se ejecuta automáticamente después de que se inicializa el contexto de Spring
    @Autowired
    SupermercadoService supermercadoService;
    @Override
    public void run(String... args) throws Exception {
        supermercadoService.precargarSupermercado();
    }
}
