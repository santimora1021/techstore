package com.techstore.controller;

import com.techstore.service.WishlistService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping("/listado")
    public String verWishlist(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        var items = wishlistService.getWishlistPorUsername(principal.getName());
        model.addAttribute("itemsWishlist", items);
        return "/wishlist/listado";
    }

    @PostMapping("/toggle")
    public String toggleWishlist(@RequestParam("idProducto") Integer idProducto,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/login";
        }
        boolean agregado = wishlistService.agregarOEliminar(principal.getName(), idProducto);
        if (agregado) {
            redirectAttributes.addFlashAttribute("todoOk", "Producto agregado a tu lista de deseos.");
        } else {
            redirectAttributes.addFlashAttribute("todoOk", "Producto removido de tu lista de deseos.");
        }
        return "redirect:/wishlist/listado";
    }

    @PostMapping("/toggle-ajax")
    @ResponseBody
    public org.springframework.http.ResponseEntity<java.util.Map<String, Object>> toggleWishlistAjax(
            @RequestParam("idProducto") Integer idProducto,
            Principal principal) {
        if (principal == null) {
            return org.springframework.http.ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED)
                    .body(java.util.Map.of("success", false, "mensaje", "Debes iniciar sesión."));
        }
        boolean agregado = wishlistService.agregarOEliminar(principal.getName(), idProducto);
        java.util.Map<String, Object> respuesta = new java.util.HashMap<>();
        respuesta.put("success", true);
        respuesta.put("agregado", agregado);
        respuesta.put("mensaje", agregado ? "Producto agregado a tu lista de deseos." : "Producto removido de tu lista de deseos.");
        return org.springframework.http.ResponseEntity.ok(respuesta);
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam("idProducto") Integer idProducto,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        if (principal != null) {
            wishlistService.eliminar(principal.getName(), idProducto);
            redirectAttributes.addFlashAttribute("todoOk", "Producto eliminado de la lista de deseos.");
        }
        return "redirect:/wishlist/listado";
    }
}