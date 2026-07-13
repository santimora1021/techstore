package com.techstore.repository;

import com.techstore.domain.Producto;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    public List<Producto> findByActivoTrue();

    // Busca productos entre un rango de precios específico
    public List<Producto> findByPrecioBetweenOrderByPrecioAsc(double precioInf, double precioSup);

    // Busca productos cuya descripción contengan el texto ingresado (ignoring case para que no importe mayúsculas/minúsculas)
    public List<Producto> findByDescripcionContainingIgnoreCase(String texto);

    // Consulta derivada que recupera los productos dentro de un rango de precios
    // y los ordena por el precio del producto ascendentemente
    public List<Producto> findByPrecioBetweenOrderByPrecioAsc(BigDecimal precioInf, BigDecimal precioSup);

    // Consulta sql que recupera los productos según su estado (activo/inactivo)
    @Query(nativeQuery = true,
            value = "SELECT * FROM producto p WHERE p.activo = :activo ORDER BY p.descripcion ASC")
    public List<Producto> consultaSQLActivo(Boolean activo);
}
