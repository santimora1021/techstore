package com.techstore.service;

import com.techstore.domain.Producto;
import com.techstore.repository.ProductoRepository;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final FirebaseStorageService firebaseStorageService;

    // Inyección directa por constructor de los componentes requeridos
    public ProductoService(ProductoRepository productoRepository, FirebaseStorageService firebaseStorageService) {
        this.productoRepository = productoRepository;
        this.firebaseStorageService = firebaseStorageService;
    }

    // 1. Recupera la lista general de productos (activos o todos)
    @Transactional(readOnly = true)
    public List<Producto> getProductos(boolean activos) {
        var lista = productoRepository.findAll();
        if (activos) {
            return lista.stream().filter(Producto::isActivo).toList();
        }
        return lista;
    }

    // 2. Obtiene un producto específico por su ID
    @Transactional(readOnly = true)
    public Optional<Producto> getProducto(Integer idProducto) {
        return productoRepository.findById(idProducto);
    }

    // 3. Guarda o actualiza un producto sincronizando la multimedia en Firebase
    @Transactional
    public void save(Producto producto, MultipartFile imagenFile) {
        producto = productoRepository.save(producto);

        if (imagenFile != null && !imagenFile.isEmpty()) {
            try {
                String urlImagen = firebaseStorageService.uploadImage(imagenFile, "producto", producto.getIdProducto());
                producto.setRutaImagen(urlImagen);
                productoRepository.save(producto);
            } catch (IOException e) {
                System.err.println("Error al sincronizar imagen con Firebase: " + e.getMessage());
            }
        }
    }

    // 4. Elimina un dispositivo del inventario por su ID
    @Transactional
    public void delete(Integer idProducto) {
        if (!productoRepository.existsById(idProducto)) {
            throw new IllegalArgumentException("El producto no existe.");
        }
        productoRepository.deleteById(idProducto);
    }

    // 5. HU-01: Filtro dinámico para las pestañas de la vitrina pública (ConsultaController)
    @Transactional(readOnly = true)
    public List<Producto> getProductosPorCategoria(Integer idCategoria) {
        return productoRepository.findByActivoTrue().stream()
                .filter(p -> p.getCategoria() != null && p.getCategoria().getIdCategoria().equals(idCategoria))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Producto> buscarPorDescripcion(String texto) {
        // Si la caja de texto viene vacía o solo con espacios, retorna la lista general completa
        if (texto == null || texto.strip().isEmpty()) {
            return productoRepository.findAll();
        }

        return productoRepository.findByDescripcionContainingIgnoreCase(texto);
    }

    @Transactional(readOnly = true)
    public List<Producto> buscarPorRangoPrecio(BigDecimal precioInf, BigDecimal precioSup) {
        return productoRepository.findByPrecioBetweenOrderByPrecioAsc(precioInf, precioSup);
    }
}
