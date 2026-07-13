package com.techstore.controller;

import com.techstore.service.CategoriaService;
import com.techstore.service.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class IndexController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;

    // Inyección por constructor de los servicios del catálogo
    public IndexController(ProductoService productoService, CategoriaService categoriaService) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/busqueda")
    public String buscarProductos(@RequestParam("texto") String texto, Model model) {
        var productos = productoService.buscarPorDescripcion(texto);
        model.addAttribute("productos", productos);
        return "index"; // Reutiliza la misma vista para mostrar los resultados
    }

    @GetMapping("/")
    public String inicio(Model model) {
        var productos = productoService.getProductos(true);
        var categorias = categoriaService.getCategorias(true);

        model.addAttribute("productos", productos);
        model.addAttribute("categorias", categorias);
        model.addAttribute("categoriaSeleccionada", 0); // 0 significa "Todo el catálogo"
        return "index";
    }
}
