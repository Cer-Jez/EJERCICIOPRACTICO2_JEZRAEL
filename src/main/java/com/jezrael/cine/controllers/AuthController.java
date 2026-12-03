package com.jezrael.cine.controllers;

import com.jezrael.cine.dto.RegistroForm;
import com.jezrael.cine.exception.ReglaNegocioException;
import com.jezrael.cine.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/registro")
    public String registro(Model modelo) {
        modelo.addAttribute("registro", new RegistroForm());
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("registro") RegistroForm form,
                            BindingResult resultado, RedirectAttributes flash) {
        if (resultado.hasErrors()) {
            return "registro";
        }
        try {
            usuarioService.registrar(form);
        } catch (ReglaNegocioException e) {
            ErroresFormulario.aplicar(resultado, e);
            return "registro";
        }
        flash.addFlashAttribute("exito", "Cuenta creada. Ya puede iniciar sesión.");
        return "redirect:/login";
    }
}
