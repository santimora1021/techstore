package com.techstore.controller;

import com.techstore.service.CategoriaService;
import com.techstore.service.ProductoService;
import java.math.BigDecimal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/pruebas") // Mantenemos el mapeo de la URL para que los botones de las pestañas funcionen sin cambiar el HTML
public class ConsultaController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;
    private final com.techstore.service.ResenaService resenaService;

    public ConsultaController(ProductoService productoService,
                              CategoriaService categoriaService,
                              com.techstore.service.ResenaService resenaService) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
        this.resenaService = resenaService;
    }

    // Método encargado de filtrar la tecnología al presionar una pestaña
    @GetMapping("/listado/{idCategoria}")
    public String listadoFiltrado(@PathVariable("idCategoria") Integer idCategoria, Model model) {
        var productos = productoService.getProductosPorCategoria(idCategoria);
        var categorias = categoriaService.getCategorias(true);

        model.addAttribute("productos", productos);
        model.addAttribute("categorias", categorias);
        model.addAttribute("categoriaSeleccionada", idCategoria);

        return "index";
    }

    @GetMapping("/busqueda")
    public String buscarPublico(@RequestParam("texto") String texto, Model model) {
        // Buscamos los productos que coincidan con la palabra clave
        var productosFiltrados = productoService.buscarPorDescripcion(texto);
        // Filtramos para asegurarnos de mostrar SOLO los que estén Activos
        var productosActivos = productosFiltrados.stream()
                .filter(com.techstore.domain.Producto::isActivo)
                .toList();

        model.addAttribute("productos", productosActivos);

        // Traemos las categorías activas para que se sigan pintando las pestañas superiores
        var categorias = categoriaService.getCategorias(true);
        model.addAttribute("categorias", categorias);

        return "/index";
    }

    @GetMapping("/producto/detalle/{idProducto}")
    public String verDetalle(@PathVariable("idProducto") Integer idProducto, Model model, java.security.Principal principal) {
        var productoOpt = productoService.getProducto(idProducto);
        if (productoOpt.isEmpty()) {
            return "redirect:/"; // Si no existe, vuelve a la vitrina principal
        }

        var producto = productoOpt.get();
        model.addAttribute("producto", producto);

        var resenas = resenaService.getResenasPorProducto(idProducto);
        var promedioCalificacion = resenaService.getPromedioCalificacion(idProducto);
        var totalResenas = resenaService.getCantidadResenas(idProducto);

        boolean haComprado = false;
        if (principal != null) {
            haComprado = resenaService.haCompradoProducto(principal.getName(), idProducto);
            resenaService.getResenaDeUsuario(principal.getName(), idProducto)
                    .ifPresent(r -> model.addAttribute("miResena", r));
        }

        model.addAttribute("resenas", resenas);
        model.addAttribute("promedioCalificacion", promedioCalificacion);
        model.addAttribute("totalResenas", totalResenas);
        model.addAttribute("haComprado", haComprado);

        return "/producto/detalle"; // Apunta a la vista de pantalla completa
    }

    // Filtramos los productos por el rango de precios seleccionado y se ordena ascendentemente
    @GetMapping("/rango-precio")
    public String buscarPorRangoPrecio(@RequestParam("precioInf") BigDecimal precioInf,
            @RequestParam("precioSup") BigDecimal precioSup,
            Model model) {
        // Buscamos los productos en el rango de precios solicitado pasándole los BigDecimals
        var productosFiltrados = productoService.buscarPorRangoPrecio(precioInf, precioSup);

        // Filtramos únicamente los productos que se encuentren activos para la vitrina pública
        var productosActivos = productosFiltrados.stream()
                .filter(com.techstore.domain.Producto::isActivo)
                .toList();

        model.addAttribute("productos", productosActivos);

        // Traemos las categorías activas para que se sigan pintando las pestañas superiores
        var categorias = categoriaService.getCategorias(true);
        model.addAttribute("categorias", categorias);

        // Mantenemos los valores en la vista para conservar el estado de la barra deslizadora
        model.addAttribute("precioInfSeleccionado", precioInf);
        model.addAttribute("precioSupSeleccionado", precioSup);

        return "/index";
    }
}