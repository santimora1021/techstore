package com.techstore.repository;

import com.techstore.domain.Factura;
import com.techstore.domain.Venta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Integer> {

    List<Venta> findByFactura(Factura factura);

    @org.springframework.data.jpa.repository.Query("SELECT COUNT(v) > 0 FROM Venta v WHERE v.factura.usuario.idUsuario = :idUsuario AND v.producto.idProducto = :idProducto")
    boolean existsByUsuarioIdAndProductoId(@org.springframework.data.repository.query.Param("idUsuario") Integer idUsuario,
                                           @org.springframework.data.repository.query.Param("idProducto") Integer idProducto);
}