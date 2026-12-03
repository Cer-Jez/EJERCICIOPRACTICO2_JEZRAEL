package com.jezrael.cine.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Datos de sesión disponibles en todas las vistas para armar el menú. */
@ControllerAdvice
public class AtributosGlobales {

    private Authentication actual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth == null || auth instanceof AnonymousAuthenticationToken || !auth.isAuthenticated()) ? null : auth;
    }

    private boolean tieneRol(String rol) {
        Authentication auth = actual();
        return auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + rol));
    }

    @ModelAttribute("ruta")
    public String ruta(HttpServletRequest request) {
        return request.getRequestURI();
    }

    @ModelAttribute("autenticado")
    public boolean autenticado() {
        return actual() != null;
    }

    @ModelAttribute("sesionCorreo")
    public String sesionCorreo() {
        Authentication auth = actual();
        return auth == null ? null : auth.getName();
    }

    @ModelAttribute("esAdmin")
    public boolean esAdmin() {
        return tieneRol("ADMIN");
    }

    @ModelAttribute("esUsuario")
    public boolean esUsuario() {
        return tieneRol("USUARIO");
    }
}
