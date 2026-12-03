package com.jezrael.cine.controllers;

import com.jezrael.cine.dto.ContactoForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ContactoController {

    @GetMapping("/contacto")
    public String formulario(Model modelo) {
        if (!modelo.containsAttribute("contacto")) {
            modelo.addAttribute("contacto", new ContactoForm());
        }
        return "contacto";
    }

    @PostMapping("/contacto")
    public String enviar(@Valid @ModelAttribute("contacto") ContactoForm form,
                         BindingResult resultado, RedirectAttributes flash) {
        if (resultado.hasErrors()) {
            return "contacto";
        }
        // El mensaje no se guarda ni se envía: se confirma en pantalla (Post/Redirect/Get).
        flash.addFlashAttribute("confirmacion", form);
        return "redirect:/contacto";
    }
}
