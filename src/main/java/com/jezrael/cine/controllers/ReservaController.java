package com.jezrael.cine.controllers;

import com.jezrael.cine.dto.ReservaForm;
import com.jezrael.cine.exception.ReglaNegocioException;
import com.jezrael.cine.service.ReservaService;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Rutas /reservas/** restringidas al rol USUARIO en SecurityConfig. El correo del titular sale siempre
 * de la sesión (Authentication), nunca de un parámetro de la petición.
 */
@Controller
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping
    public String misReservas(Authentication auth, Model modelo) {
        modelo.addAttribute("reservas", reservaService.listarDeUsuario(auth.getName()));
        return "reservas/mis-reservas";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Authentication auth, Model modelo) {
        modelo.addAttribute("reserva", reservaService.obtenerPropia(id, auth.getName()));
        return "reservas/detalle";
    }

    @PostMapping
    public String reservar(@Valid @ModelAttribute ReservaForm form, BindingResult resultado,
                           Authentication auth, RedirectAttributes flash) {
        if (resultado.hasErrors()) {
            flash.addFlashAttribute("error", resultado.getFieldErrors().get(0).getDefaultMessage());
            return "redirect:/cartelera";
        }
        try {
            reservaService.reservar(auth.getName(), form.getFuncionId(), form.getCantidad());
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/cartelera";
        }
        flash.addFlashAttribute("exito", "Reserva confirmada. ¡Disfrute la función!");
        return "redirect:/reservas";
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, Authentication auth, RedirectAttributes flash) {
        try {
            reservaService.cancelar(id, auth.getName());
            flash.addFlashAttribute("exito", "Reserva cancelada. El cupo fue liberado.");
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/reservas";
    }
}
