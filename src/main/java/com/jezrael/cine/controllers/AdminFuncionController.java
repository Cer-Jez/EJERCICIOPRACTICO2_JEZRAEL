package com.jezrael.cine.controllers;

import com.jezrael.cine.dto.FuncionForm;
import com.jezrael.cine.exception.ReglaNegocioException;
import com.jezrael.cine.service.FuncionService;
import com.jezrael.cine.service.PeliculaService;
import com.jezrael.cine.service.ReservaService;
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
@RequestMapping("/admin/funciones")
public class AdminFuncionController {

    private final FuncionService funcionService;
    private final PeliculaService peliculaService;
    private final ReservaService reservaService;

    public AdminFuncionController(FuncionService funcionService, PeliculaService peliculaService,
                                  ReservaService reservaService) {
        this.funcionService = funcionService;
        this.peliculaService = peliculaService;
        this.reservaService = reservaService;
    }

    @GetMapping
    public String listado(Model modelo) {
        modelo.addAttribute("funciones", funcionService.listarTodas());
        return "admin/funciones/listado";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model modelo) {
        modelo.addAttribute("item", funcionService.obtenerConOcupacion(id));
        modelo.addAttribute("reservas", reservaService.listarDeFuncion(id));
        return "admin/funciones/detalle";
    }

    @GetMapping("/nueva")
    public String nueva(Model modelo) {
        modelo.addAttribute("form", new FuncionForm());
        modelo.addAttribute("peliculas", peliculaService.listarActivas());
        return "admin/funciones/formulario";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model modelo) {
        modelo.addAttribute("form", funcionService.formularioDe(id));
        modelo.addAttribute("peliculas", peliculaService.listar());
        return "admin/funciones/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("form") FuncionForm form, BindingResult resultado,
                          Model modelo, RedirectAttributes flash) {
        if (!resultado.hasErrors()) {
            try {
                funcionService.guardar(form);
                flash.addFlashAttribute("exito", "Función guardada correctamente");
                return "redirect:/admin/funciones";
            } catch (ReglaNegocioException e) {
                ErroresFormulario.aplicar(resultado, e);
            }
        }
        modelo.addAttribute("peliculas", form.getId() == null
                ? peliculaService.listarActivas() : peliculaService.listar());
        return "admin/funciones/formulario";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @RequestParam boolean activa, RedirectAttributes flash) {
        funcionService.cambiarEstado(id, activa);
        flash.addFlashAttribute("exito", activa ? "Función activada" : "Función desactivada (se conserva su historial)");
        return "redirect:/admin/funciones";
    }
}
