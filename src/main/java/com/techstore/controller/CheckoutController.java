package com.techstore.controller;

import com.techstore.domain.Factura;
import com.techstore.domain.Item;
import com.techstore.domain.Usuario;
import com.techstore.domain.CheckoutDto;
import com.techstore.service.FacturaService;
import com.techstore.service.ItemService;
import com.techstore.service.UsuarioService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    private final ItemService itemService;
    private final FacturaService facturaService;
    private final UsuarioService usuarioService;

    public CheckoutController(ItemService itemService,
                              FacturaService facturaService,
                              UsuarioService usuarioService) {
        this.itemService = itemService;
        this.facturaService = facturaService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String verCheckout(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        List<Item> items = itemService.getItems();
        if (items == null || items.isEmpty()) {
            return "redirect:/carrito/listado";
        }

        double carritoTotal = 0;
        for (Item i : items) {
            carritoTotal += (i.getPrecio().doubleValue() * i.getCantidad());
        }

        CheckoutDto checkoutDto = new CheckoutDto();
        Usuario usuario = usuarioService.getUsuarioPorUsername(principal.getName()).orElse(null);
        if (usuario != null) {
            checkoutDto.setNombre(usuario.getNombre());
            checkoutDto.setApellidos(usuario.getApellidos());
            checkoutDto.setCorreo(usuario.getCorreo());
            checkoutDto.setTelefono(usuario.getTelefono());
        }

        model.addAttribute("items", items);
        model.addAttribute("carritoTotal", carritoTotal);
        model.addAttribute("checkoutDto", checkoutDto);
        return "checkout/checkout";
    }

    @PostMapping("/procesar")
    public String procesarCompra(@Valid @ModelAttribute("checkoutDto") CheckoutDto checkoutDto,
                                 BindingResult bindingResult,
                                 Model model,
                                 Principal principal,
                                 RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/login";
        }

        List<Item> items = itemService.getItems();
        if (items == null || items.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Tu carrito está vacío.");
            return "redirect:/carrito/listado";
        }

        double carritoTotal = 0;
        for (Item i : items) {
            carritoTotal += (i.getPrecio().doubleValue() * i.getCantidad());
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("items", items);
            model.addAttribute("carritoTotal", carritoTotal);
            return "checkout/checkout";
        }

        try {
            Factura factura = facturaService.procesarOrden(principal.getName(), checkoutDto);
            redirectAttributes.addFlashAttribute("checkoutInfo", checkoutDto);
            return "redirect:/checkout/confirmacion/" + factura.getIdFactura();
        } catch (Exception e) {
            model.addAttribute("items", items);
            model.addAttribute("carritoTotal", carritoTotal);
            model.addAttribute("error", e.getMessage());
            return "checkout/checkout";
        }
    }

    @GetMapping("/confirmacion/{idFactura}")
    public String verConfirmacion(@PathVariable("idFactura") Integer idFactura,
                                  Model model,
                                  Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        Factura factura = facturaService.getFactura(idFactura).orElse(null);
        if (factura == null) {
            return "redirect:/";
        }

        // Verificar que la factura pertenezca al usuario autenticado
        if (!factura.getUsuario().getUsername().equals(principal.getName())) {
            return "redirect:/";
        }

        var ventas = facturaService.getVentasPorFactura(factura);
        model.addAttribute("factura", factura);
        model.addAttribute("ventas", ventas);
        return "checkout/confirmacion";
    }
}