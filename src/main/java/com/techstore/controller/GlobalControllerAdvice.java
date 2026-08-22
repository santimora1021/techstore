package com.techstore.controller;

import com.techstore.service.ResenaService;
import com.techstore.service.WishlistService;
import java.security.Principal;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalControllerAdvice {

    private final WishlistService wishlistService;
    private final ResenaService resenaService;

    public GlobalControllerAdvice(WishlistService wishlistService, ResenaService resenaService) {
        this.wishlistService = wishlistService;
        this.resenaService = resenaService;
    }

    @ModelAttribute("wishlistIds")
    public Set<Integer> getWishlistIds(Principal principal) {
        if (principal != null) {
            return wishlistService.getWishlistPorUsername(principal.getName())
                    .stream()
                    .map(w -> w.getProducto().getIdProducto())
                    .collect(Collectors.toSet());
        }
        return Collections.emptySet();
    }

    @ModelAttribute("promediosCalificaciones")
    public Map<Integer, Double> getPromediosCalificaciones() {
        return resenaService.getMapaPromedios();
    }

    @ModelAttribute("conteosCalificaciones")
    public Map<Integer, Long> getConteosCalificaciones() {
        return resenaService.getMapaConteos();
    }
}