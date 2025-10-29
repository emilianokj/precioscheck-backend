//package com.precioscheck.comparadordeprecios.producto.services;
//
//import com.fasterxml.jackson.core.JsonProcessingException;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.precioscheck.comparadordeprecios.precio.models.Precio;
//import com.precioscheck.comparadordeprecios.producto.dtos.VtexProductDTO;
//import com.precioscheck.comparadordeprecios.producto.models.Producto;
//import com.precioscheck.comparadordeprecios.producto.repositories.ProductoRepository;
//import com.precioscheck.comparadordeprecios.supermercado.models.Supermercado;
//import com.precioscheck.comparadordeprecios.precio.services.PrecioService;
//import com.precioscheck.comparadordeprecios.producto.dtos.ComparacionDTO;
//import com.precioscheck.comparadordeprecios.producto.dtos.DetallePrecioDTO;
//import com.precioscheck.comparadordeprecios.producto.dtos.ProductoBusquedaDTO;
//import com.precioscheck.comparadordeprecios.producto.dtos.VtexCommertialOfferDTO;
//import com.precioscheck.comparadordeprecios.producto.dtos.VtexItemDTO;
//import com.precioscheck.comparadordeprecios.producto.dtos.VtexSellerDTO;
//import com.precioscheck.comparadordeprecios.supermercado.services.SupermercadoService;
//import org.springframework.stereotype.Service;
//import org.springframework.web.client.RestTemplate;
//import java.util.Arrays;
//import java.util.Collections;
//import java.util.Comparator;
//import java.util.List;
//import java.util.Optional;
//import java.util.stream.Collectors;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.http.ResponseEntity;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.client.RestClientException;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.annotation.Lazy;
//
//
//
//@Service
//public class ProductoService {
//    
//    private final RestTemplate restTemplate;
//    private final ProductoRepository productoRepository;
//    private final PrecioService precioService;
//    private final SupermercadoService supermercadoService;
//    private final ObjectMapper objectMapper;
//    @Autowired
//    @Lazy
//    private ProductoService self; 
//    
//    @Value("${api.supermercado.carrefour.productos}")
//    String URL_BASE_CARREFOUR;
//    @Value("${api.supermercado.disco.productos}")
//    String URL_BASE_DISCO;
//    private static final String RUTA_API_VTEX = "/api/catalog_system/pub/products/search";
//
//
//    public ProductoService(RestTemplate restTemplate, ProductoRepository productoRepository, PrecioService precioService, SupermercadoService supermercadoService) {
//        this.restTemplate = restTemplate;
//        this.productoRepository = productoRepository;
//        this.precioService = precioService;
//        this.supermercadoService = supermercadoService;
//        this.objectMapper = new ObjectMapper();
//    }
//    
//    public void iniciarSincronizacionTotal() {
//        System.out.println("Iniciando tarea de precarga de datos...");
//        // Obtener la lista de entidades Supermercado (requiere SupermercadoService)
//        List<Supermercado> supermercados = supermercadoService.obtenerSupermercados();
//        
//        if (supermercados.isEmpty()) {
//            System.err.println("Advertencia: No se encontraron supermercados para sincronizar.");
//            return;
//        }
//        
//        // Iterar y llamar al método privado que hace la magia de la API
//        for (Supermercado supermercado : supermercados) {
//            sincronizarPorSupermercado(supermercado);  
//        }
//        System.out.println("Tareas de precarga finalizadas.");
//    }
//    
//    // lógica de obtención de datos para un supermercado específico
//    public void sincronizarPorSupermercado(Supermercado supermercado) {
//        String nombreSupermercado = supermercado.getNombre();
//
//        // Asignar la url
//        String urlBaseApi;
//        if ("Disco".equalsIgnoreCase(nombreSupermercado)) {
//            urlBaseApi = URL_BASE_DISCO;
//        } else if ("Carrefour".equalsIgnoreCase(nombreSupermercado)) {
//            urlBaseApi = URL_BASE_CARREFOUR;
//        } else {
//            System.out.println("ADVERTENCIA: Supermercado " + nombreSupermercado + " no tiene API configurada. Saltando.");
//            return;
//        }
//
//        List<String> productosABuscar = Arrays.asList("arroz", "fideos", "harina", "azucar", "yerba", "aceite",
//                "sal", "polenta", "lentejas", "porotos", "arvejas", "pan rallado",
//                "leche", "huevos", "manteca", "queso", "yogurt", "pan", "carne",
//                "pollo", "cerdo", "fiambres", "papa", "cebolla", "tomate", "zanahoria",
//                "manzana", "banana", "naranja", "lechuga", "galletitas", "dulce de leche",
//                "cafe", "te", "cacao", "mermelada", "jabon de tocador", "shampoo", "pasta dental",
//                "papel higienico", "detergente", "lavandina", "jabon en polvo", "esponja", "acondicionador",
//                "enjuague bucal", "bebida", "gaseosa", "alcohol", "cerveza", "fernet", "vino");
//
//
//        for (String producto : productosABuscar) {
//            String urlCompleta = urlBaseApi + RUTA_API_VTEX + "?ft=" + producto;
//            System.out.println("DEBUG: Llamando a API de " + nombreSupermercado + " con URL: " + urlCompleta);
//
//            try {
//                // obtención y debugeo
//                ResponseEntity<String> response = restTemplate.getForEntity(urlCompleta, String.class);
//
//                // Manejo de errores HTTP
//                if (response.getStatusCode().isError()) {
//                    System.err.println("ERROR HTTP: La API de " + nombreSupermercado + " devolvió código " + response.getStatusCode() + " para: " + producto);
//                    continue;
//                }
//
//                String jsonRespuesta = response.getBody();
//                
//                // Si la respuesta es vacía (ej. 200 OK pero JSON vacío), el .getBody() puede ser null.
//                if (jsonRespuesta == null || jsonRespuesta.trim().isEmpty()) {
//                    System.out.println("DEBUG: Resultados vacíos de la API para: " + nombreSupermercado + " con término: " + producto + " (JSON vacío)");
//                    continue;
//                }
//                
//                // Muestra el inicio del JSON (hasta 500 caracteres) para depuración
//                System.out.println("DEBUG JSON INICIO: " + jsonRespuesta.substring(0, Math.min(jsonRespuesta.length(), 500)) + "...");
//
//                // Mapeo del String JSON a la estructura de DTOs
//                VtexProductDTO[] resultados = this.objectMapper.readValue(jsonRespuesta, VtexProductDTO[].class);
//
//                if (resultados == null || resultados.length == 0) {
//                    System.out.println("DEBUG: Resultados vacíos de la API para: " + nombreSupermercado + " con término: " + producto + " (Array vacío)");
//                    continue;
//                }
//
//                System.out.println("DEBUG: Resultados obtenidos para: " + producto + ". Mapeando " + resultados.length + " productos.");
//
//                for (VtexProductDTO dto : resultados) {
//                    try {    
//                        self.mapearYGuardar(dto, supermercado, urlBaseApi);
//                    } catch (Exception dbException) {
//                        System.err.println("ERROR DB/MAPEO: Falló al guardar DTO de " + nombreSupermercado +
//                            " para producto " + (dto != null ? dto.getProductName() : "DTO NULO") +
//                            ". Mensaje: " + dbException.getMessage());
//                    }
//                }
//            } catch (RestClientException e) { // Maneja errores de HTTP/Conexión
//                System.err.println("ERROR API REST: Falla al obtener datos de " + nombreSupermercado + " con término " + producto + ". Mensaje: " + e.getMessage());
//            } catch (com.fasterxml.jackson.core.JsonParseException | com.fasterxml.jackson.databind.JsonMappingException e) {
//                 // Nuevo catch específico para errores de formato JSON/Mapeo
//                 System.err.println("ERROR JSON MAPPING: Falló al mapear JSON de " + nombreSupermercado + " para: " + producto + ". Mensaje: " + e.getMessage());
//            } catch (JsonProcessingException e) { // Maneja otros errores
//                System.err.println("ERROR GENERAL: Fallo en el bucle de " + producto + ". Mensaje: " + e.getMessage());
//            }
//        }
//    }
//
//    /**
//     * Lógica que encuentra/crea el Producto y luego guarda su Precio.
//     * @param dto El DTO de la API.
//     * @param supermercado La entidad Supermercado (con su ID).
//     * @param urlBaseApiDetalle
//     */
//    @Transactional
//    public void mapearYGuardar(VtexProductDTO dto, Supermercado supermercado, String urlBaseApiDetalle) {
//        
//        // Extracción de datos (EAN, Precio, Imagen)
//        String codigoBarra = extraerEan(dto);
//        String urlImagen = extraerUrlImagen(dto);
//        Double precioValor = extraerPrecioDeApi(dto); 
//        
//        
//
//        if (codigoBarra == null || codigoBarra.isEmpty() || precioValor == null || precioValor < 200) {
//            System.err.println(
//            "⚠️ DESCARTE: Producto '" + dto.getProductName() + 
//            "' de " + supermercado.getNombre() + 
//            ". EAN: " + codigoBarra + 
//            ", Precio: " + precioValor
//        );
//            return;
//        }
//     
//        Optional<Producto> productoOpt = productoRepository.findByCodigoBarra(codigoBarra);
//        Producto producto;
//        // Usar orElseGet() o ifPresent/isPresent() para manejar el Optional
//        if (productoOpt.isPresent()) {
//            // Si el producto existe, obtenemos la instancia para actualizarla
//            producto = productoOpt.get();
//        } else {
//            // Si el producto NO existe, creamos una nueva instancia
//            producto = new Producto();
//            producto.setCodigoBarra(codigoBarra); // Solo se establece el CodigoBarra si es nuevo
//        }
//        
//        producto.setNombre(dto.getProductName());
//        producto.setMarca(dto.getBrand());
//        producto.setProductoUrl(dto.getLink());
//        producto.setImagenUrl(urlImagen); 
//
//        Producto productoGuardado = productoRepository.save(producto); // ¡ID asignado aquí!
//
//        // GUARDAR PRECIO (Responsabilidad DELEGADA a PrecioService)
//        // Se utiliza el ID del Producto que acaba de ser guardado.
//        precioService.guardarNuevoPrecio(
//            productoGuardado,      // Producto con ID (Foreign Key)
//            supermercado,          // Supermercado con ID (Foreign Key)
//            precioValor
//        );
//    }
//    
//    // --- Métodos de Extracción (Implementación FINAL) ---
//
//    private String extraerEan(VtexProductDTO dto) {
//        // Lógica: Accede al EAN directamente dentro del primer item.
//        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
//             return dto.getItems().get(0).getEan();
//        }
//        return null;
//    }
//
//    private String extraerUrlImagen(VtexProductDTO dto) {
//        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
//            VtexItemDTO item = dto.getItems().get(0);
//            if (item.getImages() != null && !item.getImages().isEmpty()) {
//                return item.getImages().get(0).getImageUrl();
//            }
//        }
//        return null;
//    }
//    
//    private Double extraerPrecioDeApi(VtexProductDTO dto) {
//        
//        if (dto.getItems() == null || dto.getItems().isEmpty()) {
//            return null;
//        }
//        
//        VtexItemDTO item = dto.getItems().get(0);
//        Double precioExtraido = null;
//
//        // Extraer de la respuesta de búsqueda (la rápida)
//        if (item.getSellers() != null && !item.getSellers().isEmpty()) {
//            VtexSellerDTO seller = item.getSellers().get(0);
//            precioExtraido = getPriceFromOffer(seller.getCommertialOffer());
//
//            if (precioExtraido != null && precioExtraido > 0) {
//                return precioExtraido; 
//            }
//        }
//        return null;
//    }
//    
//    // Método auxiliar
//    private Double getPriceFromOffer(VtexCommertialOfferDTO offer) {
//        if (offer == null) return null;
//
//        Double precioApi = null;
//
//        // NUEVA PRIORIDAD: El campo "Price" que tiene el valor correcto (2900).
//        // Usamos el campo 'Price' ya que el JSON lo muestra como el precio final de 2900.
//        if (offer.getPrice() != null && offer.getPrice() > 0) {
//            precioApi = offer.getPrice();
//            System.out.println("LOG: Precio extraído de 'Price'. Valor: " + precioApi);
//        } 
//
//        // Si no encontramos el precio en 'Price', intentamos 'BestPrice' (para descuentos).
//        if (precioApi == null || precioApi <= 0) {
//            if (offer.getBestPrice() != null && offer.getBestPrice() > 0) {
//                precioApi = offer.getBestPrice();
//                System.out.println("LOG: Precio extraído de 'BestPrice'. Valor: " + precioApi);
//            }
//        }
//
//        // Intentamos FullSellingPrice solo como último recurso, 
//        //    pero lo excluimos si su valor es sospechosamente bajo (como el 290 del JSON).
//        if (precioApi == null || precioApi <= 0) {
//            if (offer.getFullSellingPrice() != null && offer.getFullSellingPrice() > 500) {
//                precioApi = offer.getFullSellingPrice();
//                System.out.println("LOG: Precio extraído de 'FullSellingPrice'. Valor: " + precioApi);
//            }
//        }
//
//        return (precioApi != null && precioApi > 0) ? precioApi : null;
//    }
//    
//    public ComparacionDTO compararProductoPorCodigo(String codigoBarra) {
//
//        Optional<Producto> productoOpt = productoRepository.findByCodigoBarra(codigoBarra);
//
//        if (productoOpt.isEmpty()) {
//            return null; // Devolvemos null si no se encuentra
//        }
//
//        Producto producto = productoOpt.get();
//
//        // Obtener el precio más reciente para cada supermercado
//        List<DetallePrecioDTO> preciosComparacion = producto.getPrecios().stream()
//            // Agrupar todos los precios por el Supermercado (entidad completa)
//            .collect(Collectors.groupingBy(Precio::getSupermercado))
//
//            // Para cada grupo (Supermercado), encontrar el Precio con la fecha más reciente
//            .values().stream()
//            .map(preciosPorSuper -> preciosPorSuper.stream()
//                .max(Comparator.comparing(Precio::getFechaActualizacion))
//                // Como ya filtramos por Supermercado y el Optional estará presente, usamos get()
//                .get()) 
//
//            // Mapear SOLO los precios más recientes encontrados al DTO
//            .map(this::mapearADetallePrecioDTO)
//            .collect(Collectors.toList());
//
//        // Ordenar los DTOs finales por el valor del precio (más barato primero)
//        preciosComparacion.sort(Comparator.comparing(DetallePrecioDTO::getPrecio));
//
//        // Construir el DTO final de Comparación
//        ComparacionDTO comparacion = new ComparacionDTO();
//        comparacion.setNombreProducto(producto.getNombre());
//        comparacion.setMarca(producto.getMarca());
//        comparacion.setUrlImagen(producto.getImagenUrl());
//        comparacion.setPrecios(preciosComparacion);
//
//        return comparacion;
//    }
//    
//    private DetallePrecioDTO mapearADetallePrecioDTO(Precio precio) {
//        DetallePrecioDTO dto = new DetallePrecioDTO();
//
//        dto.setPrecio(precio.getPrecio()); 
//        dto.setSupermercadoId(precio.getSupermercado().getId());
//        dto.setNombreSupermercado(precio.getSupermercado().getNombre());
//        dto.setUrlProductoSupermercado(precio.getProducto().getProductoUrl());
//        
//
//        return dto;
//    }
//    
//    public List<ProductoBusquedaDTO> buscarSugerencias(String consulta) {
//    // validación mínima (evitar búsquedas vacías o muy cortas)
//    if (consulta == null || consulta.trim().length() < 3) {
//        return Collections.emptyList();
//    }
//    
//    // llamada al Repositorio
//    List<Producto> productosEncontrados = productoRepository.findByNombreContainingIgnoreCase(consulta.trim());
//
//    // mapeo a DTOs
//    return productosEncontrados.stream()
//        .limit(25) // Limita el número de sugerencias para no sobrecargar el frontend 
//        .map(p -> new ProductoBusquedaDTO(p.getNombre(), p.getCodigoBarra()))
//        .collect(Collectors.toList());
//    }
//}
// 