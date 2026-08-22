package com.techstore.service;

import com.techstore.domain.Producto;
import com.techstore.domain.Resena;
import com.techstore.domain.Usuario;
import com.techstore.repository.ProductoRepository;
import com.techstore.repository.ResenaRepository;
import com.techstore.repository.UsuarioRepository;
import com.techstore.repository.VentaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResenaService {

    private final ResenaRepository resenaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final VentaRepository ventaRepository;

    public ResenaService(ResenaRepository resenaRepository,
                         ProductoRepository productoRepository,
                         UsuarioRepository usuarioRepository,
                         VentaRepository ventaRepository) {
        this.resenaRepository = resenaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.ventaRepository = ventaRepository;
    }

    @Transactional(readOnly = true)
    public List<Resena> getResenasPorProducto(Integer idProducto) {
        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
        return resenaRepository.findByProductoOrderByFechaDesc(producto);
    }

    @Transactional(readOnly = true)
    public Double getPromedioCalificacion(Integer idProducto) {
        Double avg = resenaRepository.findAverageCalificacionByProductoId(idProducto);
        return avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
    }

    @Transactional(readOnly = true)
    public Long getCantidadResenas(Integer idProducto) {
        Long count = resenaRepository.countByProductoId(idProducto);
        return count != null ? count : 0L;
    }

    @Transactional(readOnly = true)
    public java.util.Map<Integer, Double> getMapaPromedios() {
        List<Object[]> resumen = resenaRepository.findResumenCalificaciones();
        java.util.Map<Integer, Double> map = new java.util.HashMap<>();
        for (Object[] row : resumen) {
            Integer idProducto = (Integer) row[0];
            Double avg = (Double) row[1];
            map.put(idProducto, avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0);
        }
        return map;
    }

    @Transactional(readOnly = true)
    public java.util.Map<Integer, Long> getMapaConteos() {
        List<Object[]> resumen = resenaRepository.findResumenCalificaciones();
        java.util.Map<Integer, Long> map = new java.util.HashMap<>();
        for (Object[] row : resumen) {
            Integer idProducto = (Integer) row[0];
            Long count = (Long) row[2];
            map.put(idProducto, count != null ? count : 0L);
        }
        return map;
    }

    @Transactional(readOnly = true)
    public boolean haCompradoProducto(String username, Integer idProducto) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByUsername(username);
        if (usuarioOpt.isEmpty()) {
            return false;
        }
        return ventaRepository.existsByUsuarioIdAndProductoId(usuarioOpt.get().getIdUsuario(), idProducto);
    }

    @Transactional(readOnly = true)
    public Optional<Resena> getResenaDeUsuario(String username, Integer idProducto) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByUsername(username);
        Optional<Producto> productoOpt = productoRepository.findById(idProducto);
        if (usuarioOpt.isEmpty() || productoOpt.isEmpty()) {
            return Optional.empty();
        }
        return resenaRepository.findByUsuarioAndProducto(usuarioOpt.get(), productoOpt.get());
    }

    @Transactional
    public Resena guardarResena(String username, Integer idProducto, Integer calificacion, String comentario) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));

        // Validar que haya comprado el producto
        if (!ventaRepository.existsByUsuarioIdAndProductoId(usuario.getIdUsuario(), idProducto)) {
            throw new IllegalStateException("Solo los clientes que hayan comprado este producto pueden dejar una reseña.");
        }

        if (calificacion == null || calificacion < 1 || calificacion > 5) {
            throw new IllegalArgumentException("La calificación debe estar entre 1 y 5 estrellas.");
        }

        if (comentario != null && comentario.length() > 500) {
            comentario = comentario.substring(0, 500);
        }

        // Si ya existe reseña, se actualiza
        Optional<Resena> existenteOpt = resenaRepository.findByUsuarioAndProducto(usuario, producto);
        Resena resena;
        if (existenteOpt.isPresent()) {
            resena = existenteOpt.get();
            resena.setCalificacion(calificacion);
            resena.setComentario(comentario);
            resena.setFecha(LocalDateTime.now());
        } else {
            resena = new Resena(usuario, producto, calificacion, comentario);
        }

        return resenaRepository.save(resena);
    }
}
