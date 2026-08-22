package com.techstore.service;

import com.techstore.domain.Factura;
import com.techstore.domain.Producto;
import com.techstore.domain.Resena;
import com.techstore.domain.Usuario;
import com.techstore.domain.Venta;
import com.techstore.repository.FacturaRepository;
import com.techstore.repository.ProductoRepository;
import com.techstore.repository.ResenaRepository;
import com.techstore.repository.UsuarioRepository;
import com.techstore.repository.VentaRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ResenaRepository resenaRepository;
    private final FacturaRepository facturaRepository;
    private final VentaRepository ventaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;

    public DataInitializer(ResenaRepository resenaRepository,
                           FacturaRepository facturaRepository,
                           VentaRepository ventaRepository,
                           UsuarioRepository usuarioRepository,
                           ProductoRepository productoRepository) {
        this.resenaRepository = resenaRepository;
        this.facturaRepository = facturaRepository;
        this.ventaRepository = ventaRepository;
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        var juanOpt = usuarioRepository.findByUsername("juan");
        var rebecaOpt = usuarioRepository.findByUsername("rebeca");
        var pedroOpt = usuarioRepository.findByUsername("pedro");

        if (juanOpt.isEmpty() || rebecaOpt.isEmpty() || pedroOpt.isEmpty()) {
            return; // Usuarios base aún no creados
        }

        Usuario juan = juanOpt.get();
        Usuario rebeca = rebecaOpt.get();
        Usuario pedro = pedroOpt.get();
        List<Usuario> usuarios = List.of(pedro, rebeca, juan);

        List<Producto> todosLosProductos = productoRepository.findAll();
        if (todosLosProductos.isEmpty()) {
            return;
        }

        // Crear una factura con compra verificada para cada usuario si no la tienen
        Factura fPedro = getOrCreateFactura(pedro);
        Factura fRebeca = getOrCreateFactura(rebeca);
        Factura fJuan = getOrCreateFactura(juan);

        // Plantillas de opiniones dinámicas por tipo de producto / general
        String[][] opiniones = {
            {"5", "¡Excelente calidad y rendimiento! Superó completamente mis expectativas, muy recomendado."},
            {"4", "Muy buen producto, buena construcción y funcionamiento impecable. Llegó a tiempo."},
            {"5", "Totalmente satisfecho con la compra. La relación precio-calidad es insuperable."},
            {"5", "Materiales de primera calidad y diseño elegante. Funciona de maravilla."},
            {"4", "Cumple perfectamente con todas las especificaciones técnicas. Excelente adquisición."}
        };

        int idx = 0;
        for (Producto producto : todosLosProductos) {
            // Asegurar que existan compras verificadas para que no falle la validación
            asegurarVenta(fPedro, producto);
            asegurarVenta(fRebeca, producto);
            asegurarVenta(fJuan, producto);

            // Agregar reseñas si el usuario no ha calificado este producto aún
            for (Usuario u : usuarios) {
                if (resenaRepository.findByUsuarioAndProducto(u, producto).isEmpty()) {
                    String[] op = opiniones[(idx++) % opiniones.length];
                    int estrellas = Integer.parseInt(op[0]);
                    String comentario = op[1];

                    // Personalizar comentarios para productos específicos conocidos
                    if (producto.getDescripcion().toLowerCase().contains("monitor") && u.getUsername().equals("pedro")) {
                        comentario = "Excelente calidad de imagen para trabajo diario y oficina. Muy satisfecho con la compra.";
                        estrellas = 5;
                    } else if (producto.getDescripcion().toLowerCase().contains("mac") && u.getUsername().equals("juan")) {
                        comentario = "Una pantalla impresionante con colores súper vivos. Perfecta para diseño gráfico y edición.";
                        estrellas = 5;
                    } else if (producto.getDescripcion().toLowerCase().contains("everex") && u.getUsername().equals("pedro")) {
                        comentario = "Teclas suaves y distribución en español correcta. Muy cómodo para jornadas largas de escritura.";
                        estrellas = 4;
                    } else if (producto.getDescripcion().toLowerCase().contains("gamer") && u.getUsername().equals("juan")) {
                        comentario = "Los switches mecánicos responden de maravilla y las luces RGB están geniales. Excelente construcción.";
                        estrellas = 5;
                    } else if (producto.getDescripcion().toLowerCase().contains("intel") && u.getUsername().equals("rebeca")) {
                        comentario = "Potencia increíble para multitarea y renderizado pesado. Rendimiento top.";
                        estrellas = 5;
                    }

                    Resena r = new Resena(u, producto, estrellas, comentario);
                    r.setFecha(LocalDateTime.now().minusDays((idx % 10) + 1));
                    resenaRepository.save(r);
                }
            }
        }
    }

    private Factura getOrCreateFactura(Usuario usuario) {
        List<Factura> facturas = facturaRepository.findByUsuarioOrderByFechaDesc(usuario);
        if (!facturas.isEmpty()) {
            return facturas.get(0);
        }
        Factura f = new Factura();
        f.setUsuario(usuario);
        f.setFecha(LocalDateTime.now().minusDays(5));
        f.setTotal(new BigDecimal("150000.00"));
        f.setEstado("Entregado");
        return facturaRepository.save(f);
    }

    private void asegurarVenta(Factura factura, Producto producto) {
        if (!ventaRepository.existsByUsuarioIdAndProductoId(factura.getUsuario().getIdUsuario(), producto.getIdProducto())) {
            Venta v = new Venta(factura, producto, producto.getPrecio() != null ? producto.getPrecio() : new BigDecimal("25000.00"), 1);
            ventaRepository.save(v);
        }
    }
}
