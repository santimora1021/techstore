package com.techstore.repository;

import com.techstore.domain.Producto;
import com.techstore.domain.Resena;
import com.techstore.domain.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ResenaRepository extends JpaRepository<Resena, Integer> {

    List<Resena> findByProductoOrderByFechaDesc(Producto producto);

    Optional<Resena> findByUsuarioAndProducto(Usuario usuario, Producto producto);

    @Query("SELECT AVG(r.calificacion) FROM Resena r WHERE r.producto.idProducto = :idProducto")
    Double findAverageCalificacionByProductoId(@Param("idProducto") Integer idProducto);

    @Query("SELECT COUNT(r) FROM Resena r WHERE r.producto.idProducto = :idProducto")
    Long countByProductoId(@Param("idProducto") Integer idProducto);

    @Query("SELECT r.producto.idProducto, AVG(r.calificacion), COUNT(r) FROM Resena r GROUP BY r.producto.idProducto")
    List<Object[]> findResumenCalificaciones();
}
