package com.techstore.repository;

import com.techstore.domain.Factura;
import com.techstore.domain.Usuario;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FacturaRepository extends JpaRepository<Factura, Integer> {

    List<Factura> findByUsuarioOrderByFechaDesc(Usuario usuario);

    List<Factura> findAllByOrderByFechaDesc();

    List<Factura> findByEstadoOrderByFechaDesc(String estado);
}