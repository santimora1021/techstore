package com.techstore.controller;

import com.techstore.service.ResenaService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/resena")
public class ResenaController {

    private final ResenaService resenaService;

    public ResenaController(ResenaService resenaService) {
        this.resenaService = resenaService;
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam("idProducto") Integer idProducto,
                          @RequestParam("calificacion") Integer calificacion,
                          @RequestParam(name = "comentario", required = false) String comentario,
                          Principal principal,
                          RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/login";
        }

        try {
            resenaService.guardarResena(principal.getName(), idProducto, calificacion, comentario);
            redirectAttributes.addFlashAttribute("todoOk", "¡Gracias! Tu reseña ha sido publicada con éxito.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/pruebas/producto/detalle/" + idProducto;
    }
}
