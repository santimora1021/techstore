package com.techstore.repository;

import com.techstore.domain.Producto;
import com.techstore.domain.Usuario;
import com.techstore.domain.Wishlist;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

    List<Wishlist> findByUsuario(Usuario usuario);

    Optional<Wishlist> findByUsuarioAndProducto(Usuario usuario, Producto producto);

    boolean existsByUsuarioAndProducto(Usuario usuario, Producto producto);

    void deleteByUsuarioAndProducto(Usuario usuario, Producto producto);
}