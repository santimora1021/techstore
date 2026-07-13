package com.techstore.controller;

import com.techstore.domain.Item;
import com.techstore.domain.Producto;
import com.techstore.service.ItemService;
import com.techstore.service.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/carrito")
public class CarritoController {

    private final ItemService itemService;
    private final ProductoService productoService;

    public CarritoController(ItemService itemService, ProductoService productoService) {
        this.itemService = itemService;
        this.productoService = productoService;
    }

    // Ver el estado actual del carrito
    @GetMapping("/listado")
    public String listado(Model model) {
        var items = itemService.getItems();
        double carritoTotal = 0;

        for (Item i : items) {
            carritoTotal += (i.getPrecio().doubleValue() * i.getCantidad());
        }

        model.addAttribute("items", items);
        model.addAttribute("carritoTotal", carritoTotal);
        return "/carrito/listado";
    }

    // Agregar un producto desde la vitrina pública
    @GetMapping("/agregar/{idProducto}")
    public String agregarItem(@PathVariable("idProducto") Integer idProducto) {
        var productoOpt = productoService.getProducto(idProducto);
        if (productoOpt.isPresent()) {
            Producto p = productoOpt.get();
            Item item = new Item();
            // Mapeamos los datos del producto al item temporal
            item.setIdProducto(p.getIdProducto());
            item.setDescripcion(p.getDescripcion());
            item.setPrecio(p.getPrecio());
            item.setExistencias(p.getExistencias());
            item.setRutaImagen(p.getRutaImagen());
            item.setActivo(p.isActivo());

            itemService.save(item);
        }
        return "redirect:/"; // Redirige a la página principal pública
    }

    // Eliminar un producto del carrito
    @GetMapping("/eliminar/{idProducto}")
    public String eliminarItem(@PathVariable("idProducto") Integer idProducto) {
        Item item = new Item();
        item.setIdProducto(idProducto);
        itemService.delete(item);
        return "redirect:/carrito/listado";
    }

    // Modificar la cantidad de un producto en el carrito
    @PostMapping("/guardar")
    public String guardarItem(Item item) {
        itemService.actualiza(item);
        return "redirect:/carrito/listado";
    }

    @PostMapping("/agregar-detalle")
    public String agregarItemDetalle(@RequestParam("idProducto") Integer idProducto,
            @RequestParam("cantidad") int cantidad) {
        var productoOpt = productoService.getProducto(idProducto);
        if (productoOpt.isPresent()) {
            Producto p = productoOpt.get();
            Item item = new Item();
            item.setIdProducto(p.getIdProducto());
            item.setDescripcion(p.getDescripcion());
            item.setPrecio(p.getPrecio());
            item.setExistencias(p.getExistencias());
            item.setRutaImagen(p.getRutaImagen());
            item.setActivo(p.isActivo());

            // Agregamos la cantidad exacta que seleccionó el usuario en la pantalla de detalle
            for (int i = 0; i < cantidad; i++) {
                itemService.save(item);
            }
        }
        return "redirect:/carrito/listado"; // Al agregarlo, lo llevamos a ver su carrito
    }
}
