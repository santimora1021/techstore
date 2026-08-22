package com.techstore.controller;

import com.techstore.domain.Factura;
import com.techstore.domain.Venta;
import com.techstore.service.FacturaService;
import java.security.Principal;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    private final FacturaService facturaService;

    public PedidoController(FacturaService facturaService) {
        this.facturaService = facturaService;
    }

    @GetMapping("/mis-pedidos")
    public String misPedidos(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        List<Factura> facturas = facturaService.getFacturasPorUsuario(principal.getName());
        model.addAttribute("facturas", facturas);
        return "pedidos/listado";
    }

    @GetMapping("/detalle/{idFactura}")
    public String detallePedido(@PathVariable("idFactura") Integer idFactura,
                                Model model,
                                Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        Factura factura = facturaService.getFacturaPorIdYUsuario(idFactura, principal.getName()).orElse(null);
        if (factura == null) {
            return "redirect:/pedidos/mis-pedidos";
        }

        List<Venta> ventas = facturaService.getVentasPorFactura(factura);
        model.addAttribute("factura", factura);
        model.addAttribute("ventas", ventas);
        return "pedidos/detalle";
    }
}
