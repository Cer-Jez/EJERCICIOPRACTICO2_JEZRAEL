package com.jezrael.cine.exception;

/** Error de negocio con mensaje apto para mostrar al usuario. Puede apuntar a un campo del formulario. */
public class ReglaNegocioException extends RuntimeException {

    private final String campo;

    public ReglaNegocioException(String mensaje) {
        this(null, mensaje);
    }

    public ReglaNegocioException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() { return campo; }
}
