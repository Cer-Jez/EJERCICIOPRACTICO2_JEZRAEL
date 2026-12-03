package com.jezrael.cine.controllers;

import com.jezrael.cine.service.FuncionService;
import com.jezrael.cine.service.PeliculaService;
import com.jezrael.cine.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    private final UsuarioService usuarioService;
    private final PeliculaService peliculaService;
    private final FuncionService funcionService;

    public AdminController(UsuarioService usuarioService, PeliculaService peliculaService,
                           FuncionService funcionService) {
        this.usuarioService = usuarioService;
        this.peliculaService = peliculaService;
        this.funcionService = funcionService;
    }

    @GetMapping("/admin")
    public String panel(Model modelo) {
        modelo.addAttribute("totalUsuarios", usuarioService.listar().size());
        modelo.addAttribute("totalPeliculas", peliculaService.listar().size());
        modelo.addAttribute("totalFunciones", funcionService.listarTodas().size());
        return "admin/index";
    }
}
