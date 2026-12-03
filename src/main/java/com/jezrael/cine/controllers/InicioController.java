package com.jezrael.cine.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    @Value("${cine.trailer.url}")
    private String urlTrailer;

    @GetMapping("/")
    public String inicio(Model modelo) {
        modelo.addAttribute("urlTrailer", urlTrailer);
        return "index";
    }
}
