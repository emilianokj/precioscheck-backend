package com.precioscheck.comparadordeprecios.producto.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.precioscheck.comparadordeprecios.precio.models.Precio;
import com.precioscheck.comparadordeprecios.producto.dtos.VtexProductDTO;
import com.precioscheck.comparadordeprecios.producto.models.Producto;
import com.precioscheck.comparadordeprecios.producto.repositories.ProductoRepository;
import com.precioscheck.comparadordeprecios.supermercado.models.Supermercado;
import com.precioscheck.comparadordeprecios.precio.services.PrecioService;
import com.precioscheck.comparadordeprecios.producto.dtos.ComparacionDTO;
import com.precioscheck.comparadordeprecios.producto.dtos.DetallePrecioDTO;
import com.precioscheck.comparadordeprecios.producto.dtos.ProductoBusquedaDTO;
import com.precioscheck.comparadordeprecios.producto.dtos.VtexCommertialOfferDTO;
import com.precioscheck.comparadordeprecios.producto.dtos.VtexItemDTO;
import com.precioscheck.comparadordeprecios.supermercado.services.SupermercadoService;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

// imports de executors
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
// 
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.math.BigDecimal;


@Service
public class ProductoService {
    
    private final RestTemplate restTemplate;
    private final ProductoRepository productoRepository;
    private final PrecioService precioService;
    private final SupermercadoService supermercadoService;
    private final ObjectMapper objectMapper;
    
    private final ExecutorService executor;

    @Value("${api.supermercado.carrefour.productos}")
    String URL_BASE_CARREFOUR;
    @Value("${api.supermercado.disco.productos}")
    String URL_BASE_DISCO;
    private static final String RUTA_API_VTEX = "/api/catalog_system/pub/products/search";


    public ProductoService(RestTemplate restTemplate, ProductoRepository productoRepository, PrecioService precioService, SupermercadoService supermercadoService) {
        this.restTemplate = restTemplate;
        this.productoRepository = productoRepository;
        this.precioService = precioService;
        this.supermercadoService = supermercadoService;
        this.objectMapper = new ObjectMapper();
        this.executor = Executors.newFixedThreadPool(8);
    }
    
    @PreDestroy
    public void shutdownExecutor() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                executor.shutdownNow(); // Forzar el cierre si no termina en 60 segundos
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
    
    public void cargarProductosMasivamente(String nombreSupermercado) {

        List<String> productosABuscar = Arrays.asList("leche", "azucar", "detergente", "cerveza", "harina",
            "arroz", "fideos", "harina", "azucar", "yerba", "aceite",
            "sal", "polenta", "lentejas", "porotos", "arvejas", "pan rallado",
            "leche", "huevos", "manteca", "queso", "yogurt", "pan", "carne",
            "pollo", "cerdo", "fiambres", "papa", "cebolla", "tomate", "zanahoria",
            "manzana", "banana", "naranja", "lechuga", "galletitas", "dulce de leche",
            "cafe", "te", "cacao", "mermelada", "jabon de tocador", "shampoo", "pasta dental",
            "papel higienico", "detergente", "lavandina", "jabon en polvo", "esponja", "acondicionador",
            "enjuague bucal", "bebida", "gaseosa", "alcohol", "cerveza", "fernet", "vino");

        Optional<Supermercado> supermercadoOpt = supermercadoService.obtenerSupermercados().stream()
            .filter(s -> s.getNombre().equalsIgnoreCase(nombreSupermercado))
            .findFirst();

        if (supermercadoOpt.isEmpty()) {
            System.err.println("ERROR: Supermercado no encontrado: " + nombreSupermercado);
            return;
        }

        Supermercado supermercado = supermercadoOpt.get();

        for (String terminoBusqueda : productosABuscar) {
            sincronizarPorBusquedaPaginada(supermercado, terminoBusqueda);
        }
        System.out.println("Carga masiva para " + nombreSupermercado + " finalizada.");
    }
    
    private void sincronizarPorBusquedaPaginada(Supermercado supermercado, String producto) {
    
        String nombreSupermercado = supermercado.getNombre();
        String urlBaseApi = getUrlBaseApi(nombreSupermercado);
        if (urlBaseApi == null) return;

        final int LIMITE_POR_PAGINA = 50; // VTEX suele tener 50 o 100
        int from = 0;
        boolean masResultados = true;
        int productosProcesados = 0;
        
        final int LIMITE_TOTAL_PRODUCTOS = 200; 

        while (masResultados) {

            // La paginación de VTEX usa _from y _to. _to debe ser (from + limit)
            String urlCompleta = urlBaseApi + RUTA_API_VTEX + "?ft=" + producto + "&_from=" + from + "&_to=" + (from + LIMITE_POR_PAGINA - 1);

            try {
                // Llamada a la API
                ResponseEntity<String> response = restTemplate.getForEntity(urlCompleta, String.class);
                String jsonRespuesta = response.getBody();

                VtexProductDTO[] resultados = null;
                if (jsonRespuesta != null && !jsonRespuesta.trim().isEmpty()) {
                    resultados = this.objectMapper.readValue(jsonRespuesta, VtexProductDTO[].class);
                }

                if (resultados == null || resultados.length == 0) {
                    // CONDICIÓN DE PARADA: Si el array está vacío, terminamos el bucle.
                    masResultados = false;
                    System.out.println("DEBUG: FIN de resultados para " + producto + " en la página " + (from / LIMITE_POR_PAGINA));
                    continue;
                }
                
                List<CompletableFuture<Void>> tasks = new java.util.ArrayList<>();

                // Procesamiento de los resultados obtenidos en esta página
                for (VtexProductDTO dto : resultados) {
                    CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                        try {
                            mapearYGuardar(dto, supermercado, urlBaseApi); 
                        } catch (Exception dbException) {
                            System.err.println("ERROR ASÍNCRONO DB/MAPEO: Falló al guardar DTO de " + nombreSupermercado + ". Mensaje: " + dbException.getMessage());
                        }
                    }, executor);
                    tasks.add(future);
                }
                CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new)).join();

                // Preparar la siguiente iteración
                productosProcesados += resultados.length;
                from += LIMITE_POR_PAGINA; // Mover el puntero de inicio a la siguiente página

                // Límite de seguridad para evitar bucles infinitos
                if (productosProcesados > LIMITE_TOTAL_PRODUCTOS) { 
                    masResultados = false;
                    System.out.println("DEBUG: Límite de seguridad alcanzado para " + producto);
                }

            } catch (RestClientException | JsonProcessingException e) {
                System.err.println("ERROR CRÍTICO API/JSON para " + producto + ". Mensaje: " + e.getMessage());
                masResultados = false; // Detener el bucle en caso de error crítico
            }
        }
    }
    
    private String getUrlBaseApi(String nombreSupermercado) {
        if ("Disco".equalsIgnoreCase(nombreSupermercado)) {
            return URL_BASE_DISCO;
        } else if ("Carrefour".equalsIgnoreCase(nombreSupermercado)) {
            return URL_BASE_CARREFOUR;
        }
        System.out.println("ADVERTENCIA: Supermercado " + nombreSupermercado + " no tiene API configurada. Saltando.");
        return null;
    }

    /**
     * Lógica que encuentra/crea el Producto y luego guarda su Precio.
     * @param dto El DTO de la API.
     * @param supermercado La entidad Supermercado (con su ID).
     * @param urlBaseApiDetalle
     */
    
    @Transactional
    public void mapearYGuardar(VtexProductDTO dto, Supermercado supermercado, String urlBaseApiDetalle) {
        
        // Extracción de datos (EAN, Precio, Imagen)
        String codigoBarra = extraerEan(dto);
        String urlImagen = extraerUrlImagen(dto); 
        VtexCommertialOfferDTO offer = extraerOfertaComercial(dto); 
        
        if (codigoBarra != null) {
            codigoBarra = codigoBarra.trim(); 
        }
        
        Double precioValor = getPriceFromOffer(offer); 
        

        if (codigoBarra == null || codigoBarra.isEmpty() || precioValor == null || precioValor < 200) {
            System.err.println(
            " DESCARTE: Producto '" + dto.getProductName() + 
            "' de " + supermercado.getNombre() + 
            ". EAN: " + codigoBarra + 
            ", Precio: " + precioValor
        );
            return;
        }
        
        // LOG DE VERIFICACIÓN CLAVE: Muestra el EAN real con el que buscarás.
        System.out.println("✅ PROCESANDO: '" + dto.getProductName() + "' con EAN: " + codigoBarra);
     
        Optional<Producto> productoOpt = productoRepository.findByCodigoBarra(codigoBarra);
        Producto producto;
        // Usar orElseGet() o ifPresent/isPresent() para manejar el Optional
        if (productoOpt.isPresent()) {
            // Si el producto existe, obtenemos la instancia para actualizarla
            producto = productoOpt.get();
            System.out.println("   - Encontrado. ID: " + producto.getId() + ". Actualizando...");
        } else {
            // Si el producto NO existe, creamos una nueva instancia
            producto = new Producto();
            producto.setCodigoBarra(codigoBarra); // Solo se establece el CodigoBarra si es nuevo
            System.out.println("   - NO Encontrado. Creando nuevo registro.");
        }
        
        producto.setNombre(dto.getProductName());
        producto.setMarca(dto.getBrand());
        producto.setProductoUrl(dto.getLink());
        producto.setImagenUrl(urlImagen); 

        Producto productoGuardado = productoRepository.save(producto);

        // GUARDAR PRECIO (Responsabilidad DELEGADA a PrecioService)
        // Se utiliza el ID del Producto que acaba de ser guardado.
        precioService.guardarNuevoPrecio(
            productoGuardado,      // Producto con ID (Foreign Key)
            supermercado,          // Supermercado con ID (Foreign Key)
            precioValor
        );
    }
    
    // --- Métodos de Extracción (Implementación FINAL) ---

    private String extraerEan(VtexProductDTO dto) {
        // Lógica: Accede al EAN directamente dentro del primer item.
        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
             return dto.getItems().get(0).getEan();
        }
        return null;
    }

    private String extraerUrlImagen(VtexProductDTO dto) {
        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            VtexItemDTO item = dto.getItems().get(0);
            if (item.getImages() != null && !item.getImages().isEmpty()) {
                return item.getImages().get(0).getImageUrl();
            }
        }
        return null;
    }
    
    // Método auxiliar
    private Double getPriceFromOffer(VtexCommertialOfferDTO offer) {
        if (offer == null) return null;

        Double precioApi = null;

        // NUEVA PRIORIDAD: El campo "Price" que tiene el valor correcto (2900).
        // Usamos el campo 'Price' ya que el JSON lo muestra como el precio final de 2900.
        if (offer.getPrice() != null && offer.getPrice() > 0) {
            precioApi = offer.getPrice();
            System.out.println("LOG: Precio extraído de 'Price'. Valor: " + precioApi);
        } 

        // Si no encontramos el precio en 'Price', intentamos 'BestPrice' (para descuentos).
        if (precioApi == null || precioApi <= 0) {
            if (offer.getBestPrice() != null && offer.getBestPrice() > 0) {
                precioApi = offer.getBestPrice();
                System.out.println("LOG: Precio extraído de 'BestPrice'. Valor: " + precioApi);
            }
        }

        // Intentamos FullSellingPrice solo como último recurso, 
        //    pero lo excluimos si su valor es sospechosamente bajo (como el 290 del JSON).
        if (precioApi == null || precioApi <= 0) {
            if (offer.getFullSellingPrice() != null && offer.getFullSellingPrice() > 500) {
                precioApi = offer.getFullSellingPrice();
                System.out.println("LOG: Precio extraído de 'FullSellingPrice'. Valor: " + precioApi);
            }
        }

        return (precioApi != null && precioApi > 0) ? precioApi : null;
    }
    
    /**
     * Busca todos los productos que contengan el nombre y devuelve el precio más
     * bajo y más reciente encontrado para cada supermercado dentro de ese grupo.
     * @param nombreNormalizado El nombre (o parte del nombre) a buscar.
     * @return 
     */
    @Transactional
    public ComparacionDTO compararProductoPorNombreAgrupado(String nombreNormalizado) {
        
        // 1. Obtener TODOS los productos que coinciden con el nombre
        List<Producto> productosSimilares = productoRepository.findByNombreContainingIgnoreCase(nombreNormalizado);

        if (productosSimilares.isEmpty()) {
             System.out.println("ADVERTENCIA: No se encontraron productos similares para: " + nombreNormalizado);
             return null;
        }

        Map<Supermercado, DetallePrecioDTO> mejoresPrecios = new HashMap<>();
        ComparacionDTO comparacion = new ComparacionDTO();
        // Usamos el nombre buscado como título principal
        comparacion.setNombreProducto(nombreNormalizado); 

        for (Producto producto : productosSimilares) {
            
            // Filtramos los precios de ESTE producto para obtener el más reciente de cada supermercado.
            List<Precio> preciosRecientes = producto.getPrecios().stream()
                    .collect(Collectors.groupingBy(Precio::getSupermercado))
                    .values().stream()
                    .map(preciosPorSuper -> preciosPorSuper.stream()
                        .max(Comparator.comparing(Precio::getFechaActualizacion))
                        .orElse(null))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            for (Precio precio : preciosRecientes) {
                // Es una buena práctica asegurar que el objeto no sea null (aunque ya se filtra antes)
                if (precio == null || precio.getSupermercado() == null) {
                    continue; 
                }

                Supermercado s = precio.getSupermercado();

                // 1. Convertir el Double a BigDecimal para la comparación
                BigDecimal precioActualBd = BigDecimal.valueOf(precio.getPrecio().doubleValue());

                // 2. Obtener el mejor precio ALMACENADO (si existe)
                DetallePrecioDTO precioAlmacenadoDto = mejoresPrecios.get(s);

                // ⭐️ Lógica de Agrupación CORREGIDA:
                // Si NO hay precio almacenado (precioAlmacenadoDto es null)
                // O si el precio actual es menor (< 0) que el precio almacenado (BigDecimal.compareTo)
                if (precioAlmacenadoDto == null || precioActualBd.compareTo(precioAlmacenadoDto.getPrecio()) < 0) {

                    // Mapeamos y guardamos (mapearADetallePrecioDTO se encarga de la conversión)
                    DetallePrecioDTO dto = mapearADetallePrecioDTO(precio);
                    mejoresPrecios.put(s, dto);

                    // Usamos el primer producto válido para setear la imagen y marca
                    if (comparacion.getUrlImagen() == null) {
                        comparacion.setUrlImagen(producto.getImagenUrl());
                        comparacion.setMarca(producto.getMarca());
                    }
                }
            }
        }
        // Ordenar los precios finales
        List<DetallePrecioDTO> preciosFinales = new ArrayList<>(mejoresPrecios.values());
        preciosFinales.sort(Comparator.comparing(DetallePrecioDTO::getPrecio));

        comparacion.setPrecios(preciosFinales);
        return comparacion;
    }
        
    
    private DetallePrecioDTO mapearADetallePrecioDTO(Precio precio) {
        DetallePrecioDTO dto = new DetallePrecioDTO();

        dto.setPrecio(BigDecimal.valueOf(precio.getPrecio().doubleValue()));  
        dto.setSupermercadoId(precio.getSupermercado().getId());
        dto.setNombreSupermercado(precio.getSupermercado().getNombre());
        dto.setUrlProductoSupermercado(precio.getProducto().getProductoUrl());
        

        return dto;
    }
    
    public List<ProductoBusquedaDTO> buscarSugerencias(String consulta) {
    // validación mínima (evitar búsquedas vacías o muy cortas)
    if (consulta == null || consulta.trim().length() < 3) {
        return Collections.emptyList();
    }
    
    // llamada al Repositorio
    List<Producto> productosEncontrados = productoRepository.findTop25ByNombreContainingIgnoreCase(consulta.trim());

    // mapeo a DTOs
    return productosEncontrados.stream()
        .map(p -> new ProductoBusquedaDTO(p.getNombre(), p.getCodigoBarra()))
        .collect(Collectors.toList());
    }
    
    private VtexCommertialOfferDTO extraerOfertaComercial(VtexProductDTO dto) {
    if (dto.getItems() != null && !dto.getItems().isEmpty()) {
        VtexItemDTO item = dto.getItems().get(0);
        if (item.getSellers() != null && !item.getSellers().isEmpty()) {
            return item.getSellers().get(0).getCommertialOffer();
        }
    }
    return null;
}
}
 