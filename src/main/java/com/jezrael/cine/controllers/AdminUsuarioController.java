package com.jezrael.cine.controllers;

import com.jezrael.cine.dto.UsuarioForm;
import com.jezrael.cine.exception.ReglaNegocioException;
import com.jezrael.cine.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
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
@RequestMapping("/admin/usuarios")
public class AdminUsuarioController {

    private final UsuarioService usuarioService;

    public AdminUsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String listado(Model modelo) {
        modelo.addAttribute("usuarios", usuarioService.listar());
        return "admin/usuarios/listado";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model modelo) {
        modelo.addAttribute("usuario", usuarioService.obtener(id));
        return "admin/usuarios/detalle";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model modelo) {
        modelo.addAttribute("form", new UsuarioForm());
        modelo.addAttribute("roles", usuarioService.listarRoles());
        return "admin/usuarios/formulario";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model modelo) {
        modelo.addAttribute("form", usuarioService.formularioDe(id));
        modelo.addAttribute("roles", usuarioService.listarRoles());
        return "admin/usuarios/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("form") UsuarioForm form, BindingResult resultado,
                          Authentication auth, Model modelo, RedirectAttributes flash) {
        if (!resultado.hasErrors()) {
            try {
                if (form.getId() == null) {
                    usuarioService.crear(form);
                } else {
                    usuarioService.actualizar(form, auth.getName());
                }
                flash.addFlashAttribute("exito", "Usuario guardado correctamente");
                return "redirect:/admin/usuarios";
            } catch (ReglaNegocioException e) {
                ErroresFormulario.aplicar(resultado, e);
            }
        }
        modelo.addAttribute("roles", usuarioService.listarRoles());
        return "admin/usuarios/formulario";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @RequestParam boolean activo,
                                Authentication auth, RedirectAttributes flash) {
        try {
            usuarioService.cambiarEstado(id, activo, auth.getName());
            flash.addFlashAttribute("exito", activo ? "Usuario activado" : "Usuario desactivado");
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }
}
