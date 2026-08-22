package com.techstore.service;

import com.techstore.domain.Factura;
import com.techstore.domain.Item;
import com.techstore.domain.Producto;
import com.techstore.domain.Usuario;
import com.techstore.domain.Venta;
import com.techstore.domain.CheckoutDto;
import com.techstore.repository.FacturaRepository;
import com.techstore.repository.ProductoRepository;
import com.techstore.repository.UsuarioRepository;
import com.techstore.repository.VentaRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FacturaService {

    private final FacturaRepository facturaRepository;
    private final VentaRepository ventaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ItemService itemService;
    private final CorreoService correoService;

    public FacturaService(FacturaRepository facturaRepository,
                          VentaRepository ventaRepository,
                          ProductoRepository productoRepository,
                          UsuarioRepository usuarioRepository,
                          ItemService itemService,
                          CorreoService correoService) {
        this.facturaRepository = facturaRepository;
        this.ventaRepository = ventaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.itemService = itemService;
        this.correoService = correoService;
    }

    @Transactional
    public Factura procesarOrden(String username, CheckoutDto checkoutDto) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        List<Item> items = itemService.getItems();
        if (items == null || items.isEmpty()) {
            throw new IllegalStateException("El carrito de compras está vacío.");
        }

        // 1. Calcular el total del pedido
        BigDecimal total = BigDecimal.ZERO;
        for (Item item : items) {
            BigDecimal subtotal = item.getPrecio().multiply(BigDecimal.valueOf(item.getCantidad()));
            total = total.add(subtotal);
        }

        // 2. Crear y persistir la Factura
        Factura factura = new Factura();
        factura.setUsuario(usuario);
        factura.setFecha(LocalDateTime.now());
        factura.setTotal(total);
        factura.setEstado("Pagada");
        factura = facturaRepository.save(factura);

        // 3. Crear los registros de Venta y actualizar inventario
        for (Item item : items) {
            Producto producto = productoRepository.findById(item.getIdProducto())
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + item.getDescripcion()));

            // Validar y descontar existencias
            int stockActual = producto.getExistencias() != null ? producto.getExistencias() : 0;
            int cantidadComprada = item.getCantidad();
            if (stockActual < cantidadComprada) {
                throw new IllegalStateException("Stock insuficiente para el producto: " + producto.getDescripcion());
            }
            producto.setExistencias(stockActual - cantidadComprada);
            productoRepository.save(producto);

            // Registrar detalle de venta
            Venta venta = new Venta(factura, producto, item.getPrecio(), cantidadComprada);
            ventaRepository.save(venta);
        }

        // 4. Limpiar el carrito de compras
        itemService.limpiar();

        return factura;
    }

    @Transactional(readOnly = true)
    public Optional<Factura> getFactura(Integer idFactura) {
        return facturaRepository.findById(idFactura);
    }

    @Transactional(readOnly = true)
    public List<Factura> getFacturasPorUsuario(String username) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + username));
        return facturaRepository.findByUsuarioOrderByFechaDesc(usuario);
    }

    @Transactional(readOnly = true)
    public List<Factura> getTodasFacturas() {
        return facturaRepository.findAllByOrderByFechaDesc();
    }

    @Transactional(readOnly = true)
    public List<Factura> getFacturasPorEstado(String estado) {
        if (estado == null || estado.isBlank() || estado.equalsIgnoreCase("TODOS")) {
            return facturaRepository.findAllByOrderByFechaDesc();
        }
        return facturaRepository.findByEstadoOrderByFechaDesc(estado);
    }

    @Transactional(readOnly = true)
    public Optional<Factura> getFacturaPorIdYUsuario(Integer idFactura, String username) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + username));
        return facturaRepository.findById(idFactura)
                .filter(f -> f.getUsuario() != null && f.getUsuario().getIdUsuario().equals(usuario.getIdUsuario()));
    }

    @Transactional
    public Factura actualizarEstado(Integer idFactura, String nuevoEstado) {
        Factura factura = facturaRepository.findById(idFactura)
                .orElseThrow(() -> new IllegalArgumentException("Factura no encontrada con ID: " + idFactura));

        String estadoAnterior = factura.getEstado();
        factura.setEstado(nuevoEstado);
        factura = facturaRepository.save(factura);

        // Notificar al cliente si cuenta con correo válido
        if (factura.getUsuario() != null && factura.getUsuario().getCorreo() != null && !factura.getUsuario().getCorreo().isBlank()) {
            try {
                enviarNotificacionCambioEstado(factura, estadoAnterior, nuevoEstado);
            } catch (Exception e) {
                // Log and continue
            }
        }

        return factura;
    }

    private void enviarNotificacionCambioEstado(Factura factura, String estadoAnterior, String nuevoEstado) throws jakarta.mail.MessagingException {
        String correo = factura.getUsuario().getCorreo();
        String asunto = "Actualización de tu pedido #" + factura.getIdFactura() + " - TechStore";

        String colorBadge = "#0d6efd";
        if ("Entregado".equalsIgnoreCase(nuevoEstado)) colorBadge = "#198754";
        else if ("Anulado".equalsIgnoreCase(nuevoEstado)) colorBadge = "#dc3545";
        else if ("Enviado".equalsIgnoreCase(nuevoEstado)) colorBadge = "#0dcaf0";
        else if ("Pendiente".equalsIgnoreCase(nuevoEstado)) colorBadge = "#ffc107";

        StringBuilder html = new StringBuilder();
        html.append("<div style='font-family: Arial, sans-serif; max-width: 600px; margin: auto; padding: 25px; border: 1px solid #e0e0e0; border-radius: 12px; background-color: #ffffff;'>");
        html.append("<div style='text-align: center; margin-bottom: 20px;'>");
        html.append("<h2 style='color: #0d6efd; margin: 0;'>TechStore</h2>");
        html.append("<p style='color: #888; font-size: 13px; margin: 5px 0 0 0;'>Actualización del Estado de tu Compra</p>");
        html.append("</div>");
        html.append("<h3 style='color: #333; margin-top: 0;'>¡Hola, ").append(factura.getUsuario().getNombre()).append("!</h3>");
        html.append("<p style='font-size: 15px; color: #555; line-height: 1.5;'>Te informamos que el estado de tu pedido <strong>#").append(factura.getIdFactura()).append("</strong> ha sido modificado.</p>");
        
        html.append("<div style='background-color: #f8f9fa; padding: 18px; border-radius: 10px; margin: 20px 0; border: 1px solid #eee;'>");
        html.append("<p style='margin: 6px 0; font-size: 15px;'><strong>Nuevo Estado:</strong> <span style='background-color: ").append(colorBadge).append("; color: white; padding: 4px 12px; border-radius: 20px; font-weight: bold; font-size: 13px;'>").append(nuevoEstado).append("</span></p>");
        html.append("<p style='margin: 6px 0; font-size: 15px;'><strong>Total de la Orden:</strong> ¢").append(String.format("%,.2f", factura.getTotal())).append("</p>");
        html.append("</div>");
        
        html.append("<p style='font-size: 14px; color: #666;'>Puedes revisar el desglose y comprobante de tu compra en cualquier momento en tu sección de <strong>Mis Pedidos</strong>.</p>");
        html.append("<div style='text-align: center; margin-top: 25px; margin-bottom: 25px;'>");
        html.append("<a href='http://localhost/pedidos/detalle/").append(factura.getIdFactura()).append("' style='background-color: #0d6efd; color: #ffffff; padding: 12px 25px; text-decoration: none; border-radius: 25px; font-weight: bold; display: inline-block;'>Ver Detalle de Mi Pedido</a>");
        html.append("</div>");
        html.append("<hr style='border: none; border-top: 1px solid #eeeeee; margin: 25px 0;'/>");
        html.append("<p style='font-size: 12px; color: #999999; text-align: center; margin: 0;'>TechStore Costa Rica &bull; Soporte y Tecnología a tu alcance</p>");
        html.append("</div>");

        correoService.enviarCorreoHtml(correo, asunto, html.toString());
    }

    @Transactional(readOnly = true)
    public List<Venta> getVentasPorFactura(Factura factura) {
        return ventaRepository.findByFactura(factura);
    }
}