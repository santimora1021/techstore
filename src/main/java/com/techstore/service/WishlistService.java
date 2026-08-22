package com.techstore.service;

import com.techstore.domain.Producto;
import com.techstore.domain.Usuario;
import com.techstore.domain.Wishlist;
import com.techstore.repository.ProductoRepository;
import com.techstore.repository.UsuarioRepository;
import com.techstore.repository.WishlistRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;

    public WishlistService(WishlistRepository wishlistRepository,
            UsuarioRepository usuarioRepository,
            ProductoRepository productoRepository) {
        this.wishlistRepository = wishlistRepository;
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
    }

    @Transactional(readOnly = true)
    public List<Wishlist> getWishlistPorUsername(String username) {
        Usuario usuario = usuarioRepository.findByUsername(username).orElse(null);
        if (usuario != null) {
            return wishlistRepository.findByUsuario(usuario);
        }
        return List.of();
    }

    @Transactional
    public boolean agregarOEliminar(String username, Integer idProducto) {
        Usuario usuario = usuarioRepository.findByUsername(username).orElse(null);
        Producto producto = productoRepository.findById(idProducto).orElse(null);

        if (usuario != null && producto != null) {
            var existe = wishlistRepository.findByUsuarioAndProducto(usuario, producto);
            if (existe.isPresent()) {
                wishlistRepository.delete(existe.get());
                return false; // Eliminado
            } else {
                wishlistRepository.save(new Wishlist(usuario, producto));
                return true; // Agregado
            }
        }
        return false;
    }

    @Transactional
    public void eliminar(String username, Integer idProducto) {
        Usuario usuario = usuarioRepository.findByUsername(username).orElse(null);
        Producto producto = productoRepository.findById(idProducto).orElse(null);
        if (usuario != null && producto != null) {
            wishlistRepository.deleteByUsuarioAndProducto(usuario, producto);
        }
    }
}