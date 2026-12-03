package com.jezrael.cine.controllers;

import com.jezrael.cine.exception.ReglaNegocioException;
import org.springframework.validation.BindingResult;

/** Traslada un error de negocio al formulario: al campo indicado o como error global. */
final class ErroresFormulario {

    private ErroresFormulario() {
    }

    static void aplicar(BindingResult resultado, ReglaNegocioException e) {
        if (e.getCampo() != null) {
            resultado.rejectValue(e.getCampo(), "regla", e.getMessage());
        } else {
            resultado.reject("regla", e.getMessage());
        }
    }
}
