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

    
    public ProductoService(ProductoRepository productoRepository, FirebaseStorageService firebaseStorageService) {
        this.productoRepository = productoRepository;
        this.firebaseStorageService = firebaseStorageService;
    }

    // Obtener productos (activos o todos)
    @Transactional(readOnly = true)
    public List<Producto> getProductos(boolean activos) {
        var lista = productoRepository.findAll();
        if (activos) {
            return lista.stream().filter(Producto::isActivo).toList();
        }
        return lista;
    }

    // Obtener un producto por ID
    @Transactional(readOnly = true)
    public Optional<Producto> getProducto(Integer idProducto) {
        return productoRepository.findById(idProducto);
    }

    // Guardar o actualizar un producto y su imagen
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

    // Eliminar un producto por ID
    @Transactional
    public void delete(Integer idProducto) {
        if (!productoRepository.existsById(idProducto)) {
            throw new IllegalArgumentException("El producto no existe.");
        }
        productoRepository.deleteById(idProducto);
    }

    // Filtro de productos por categoría para la vitrina pública
    @Transactional(readOnly = true)
    public List<Producto> getProductosPorCategoria(Integer idCategoria) {
        return productoRepository.findByActivoTrue().stream()
                .filter(p -> p.getCategoria() != null && p.getCategoria().getIdCategoria().equals(idCategoria))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Producto> buscarPorDescripcion(String texto) {
        // Retorna la lista completa si el texto está vacío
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
