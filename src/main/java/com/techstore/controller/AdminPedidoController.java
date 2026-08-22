package com.techstore.controller;

import com.techstore.domain.Factura;
import com.techstore.domain.Venta;
import com.techstore.service.FacturaService;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/pedidos")
public class AdminPedidoController {

    private final FacturaService facturaService;

    public AdminPedidoController(FacturaService facturaService) {
        this.facturaService = facturaService;
    }

    @GetMapping
    public String listado(@RequestParam(name = "estado", required = false, defaultValue = "TODOS") String estado,
                          Model model) {
        List<Factura> facturas;
        if ("TODOS".equalsIgnoreCase(estado)) {
            facturas = facturaService.getTodasFacturas();
        } else {
            facturas = facturaService.getFacturasPorEstado(estado);
        }

        // Métricas de conteo
        List<Factura> todas = facturaService.getTodasFacturas();
        long totalPedidos = todas.size();
        long totalPendientes = todas.stream().filter(f -> "Pendiente".equalsIgnoreCase(f.getEstado())).count();
        long totalPagadas = todas.stream().filter(f -> "Pagada".equalsIgnoreCase(f.getEstado())).count();
        long totalEnviadas = todas.stream().filter(f -> "Enviado".equalsIgnoreCase(f.getEstado())).count();
        long totalEntregadas = todas.stream().filter(f -> "Entregado".equalsIgnoreCase(f.getEstado())).count();
        long totalAnuladas = todas.stream().filter(f -> "Anulado".equalsIgnoreCase(f.getEstado())).count();

        model.addAttribute("facturas", facturas);
        model.addAttribute("estadoActual", estado);
        model.addAttribute("totalPedidos", totalPedidos);
        model.addAttribute("totalPendientes", totalPendientes);
        model.addAttribute("totalPagadas", totalPagadas);
        model.addAttribute("totalEnviadas", totalEnviadas);
        model.addAttribute("totalEntregadas", totalEntregadas);
        model.addAttribute("totalAnuladas", totalAnuladas);

        return "admin/pedidos/listado";
    }

    @GetMapping("/detalle/{idFactura}")
    public String detalle(@PathVariable("idFactura") Integer idFactura, Model model) {
        Factura factura = facturaService.getFactura(idFactura).orElse(null);
        if (factura == null) {
            return "redirect:/admin/pedidos";
        }

        List<Venta> ventas = facturaService.getVentasPorFactura(factura);
        model.addAttribute("factura", factura);
        model.addAttribute("ventas", ventas);
        return "admin/pedidos/detalle";
    }

    @PostMapping("/cambiar-estado")
    public String cambiarEstado(@RequestParam("idFactura") Integer idFactura,
                                @RequestParam("nuevoEstado") String nuevoEstado,
                                @RequestParam(name = "origen", required = false, defaultValue = "listado") String origen,
                                RedirectAttributes redirectAttributes) {
        try {
            facturaService.actualizarEstado(idFactura, nuevoEstado);
            redirectAttributes.addFlashAttribute("todoOk", "El estado del pedido #" + idFactura + " se actualizó a '" + nuevoEstado + "' y se notificó al cliente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar el estado: " + e.getMessage());
        }

        if ("detalle".equalsIgnoreCase(origen)) {
            return "redirect:/admin/pedidos/detalle/" + idFactura;
        }
        return "redirect:/admin/pedidos";
    }
}
