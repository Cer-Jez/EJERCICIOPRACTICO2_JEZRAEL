package com.jezrael.cine.controllers;

import com.jezrael.cine.dto.FiltroCartelera;
import com.jezrael.cine.repository.PeliculaRepository;
import com.jezrael.cine.service.FuncionService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
public class CarteleraController {

    private final FuncionService funcionService;
    private final PeliculaRepository peliculaRepo;

    public CarteleraController(FuncionService funcionService, PeliculaRepository peliculaRepo) {
        this.funcionService = funcionService;
        this.peliculaRepo = peliculaRepo;
    }

    @GetMapping("/cartelera")
    public String cartelera(@Valid @ModelAttribute("filtro") FiltroCartelera filtro,
                            BindingResult resultado, Model modelo) {
        if (resultado.hasErrors()) {
            // Fecha ilegible o texto demasiado largo: se ignora el filtro y se muestra la cartelera completa.
            modelo.addAttribute("filtroInvalido", true);
            filtro = new FiltroCartelera();
            modelo.addAttribute("filtro", filtro);
        } else if (filtro.getDesde() != null && filtro.getHasta() != null
                && filtro.getHasta().isBefore(filtro.getDesde())) {
            modelo.addAttribute("rangoInvalido", true);
            modelo.addAttribute("funciones", java.util.List.of());
            modelo.addAttribute("generos", peliculaRepo.listarGenerosActivos());
            return "cartelera";
        }
        modelo.addAttribute("funciones", funcionService.consultarCartelera(filtro));
        modelo.addAttribute("generos", peliculaRepo.listarGenerosActivos());
        return "cartelera";
    }
}
