package com.jezrael.cine.controllers;

import com.jezrael.cine.dto.PeliculaForm;
import com.jezrael.cine.service.PeliculaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/peliculas")
public class AdminPeliculaController {

    private final PeliculaService peliculaService;

    public AdminPeliculaController(PeliculaService peliculaService) {
        this.peliculaService = peliculaService;
    }

    @GetMapping
    public String listado(Model modelo) {
        modelo.addAttribute("peliculas", peliculaService.listar());
        return "admin/peliculas/listado";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model modelo) {
        modelo.addAttribute("pelicula", peliculaService.obtener(id));
        return "admin/peliculas/detalle";
    }

    @GetMapping("/nueva")
    public String nueva(Model modelo) {
        modelo.addAttribute("form", new PeliculaForm());
        return "admin/peliculas/formulario";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model modelo) {
        modelo.addAttribute("form", peliculaService.formularioDe(id));
        return "admin/peliculas/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("form") PeliculaForm form, BindingResult resultado,
                          RedirectAttributes flash) {
        if (resultado.hasErrors()) {
            return "admin/peliculas/formulario";
        }
        peliculaService.guardar(form);
        flash.addFlashAttribute("exito", "Película guardada correctamente");
        return "redirect:/admin/peliculas";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @RequestParam boolean activa, RedirectAttributes flash) {
        peliculaService.cambiarEstado(id, activa);
        flash.addFlashAttribute("exito", activa ? "Película activada" : "Película desactivada");
        return "redirect:/admin/peliculas";
    }
}
