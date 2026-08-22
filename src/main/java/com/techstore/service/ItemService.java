package com.techstore.service;

import com.techstore.domain.Item;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ItemService {

    // Lista que simula el carrito de compras temporal
    private final List<Item> listaItems = new ArrayList<>();

    public List<Item> getItems() {
        return listaItems;
    }

    // Agregar un producto al carrito o sumarle uno si ya existe
    public void save(Item item) {
        boolean existe = false;
        for (Item i : listaItems) {
            if (i.getIdProducto().equals(item.getIdProducto())) {
                // Si ya existe en el carrito, solo aumentamos la cantidad
                i.setCantidad(i.getCantidad() + 1);
                existe = true;
                break;
            }
        }
        if (!existe) {
            item.setCantidad(1);
            listaItems.add(item);
        }
    }

    // Eliminar un producto por completo del carrito
    public void delete(Item item) {
        listaItems.removeIf(i -> i.getIdProducto().equals(item.getIdProducto()));
    }

    // Obtener un item específico
    public Item getItem(Item item) {
        for (Item i : listaItems) {
            if (i.getIdProducto().equals(item.getIdProducto())) {
                return i;
            }
        }
        return null;
    }

    // Modificar la cantidad directamente (para la página del carrito)
    public void actualiza(Item item) {
        for (Item i : listaItems) {
            if (i.getIdProducto().equals(item.getIdProducto())) {
                i.setCantidad(item.getCantidad());
                break;
            }
        }
    }

    // Vaciar el carrito completo
    public void limpiar() {
        listaItems.clear();
    }
}