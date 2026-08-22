package com.techstore.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Entity
@Table(name = "venta")
public class Venta implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_venta")
    private Integer idVenta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_factura", nullable = false)
    private Factura factura;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @Column(name = "precio_historico", precision = 12, scale = 2, nullable = false)
    private BigDecimal precioHistorico;

    @Column(nullable = false)
    private Integer cantidad;

    public Venta() {
    }

    public Venta(Factura factura, Producto producto, BigDecimal precioHistorico, Integer cantidad) {
        this.factura = factura;
        this.producto = producto;
        this.precioHistorico = precioHistorico;
        this.cantidad = cantidad;
    }
}