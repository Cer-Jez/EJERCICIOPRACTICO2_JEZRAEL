package com.jezrael.cine.dto;

import com.jezrael.cine.domain.Funcion;

/** Función junto con su ocupación actual, para mostrar el cupo restante. */
public class FuncionDisponible {

    private final Funcion funcion;
    private final long reservadas;

    public FuncionDisponible(Funcion funcion, long reservadas) {
        this.funcion = funcion;
        this.reservadas = reservadas;
    }

    public Funcion getFuncion() { return funcion; }
    public long getReservadas() { return reservadas; }
    public long getDisponibles() { return Math.max(0, funcion.getCapacidad() - reservadas); }
    public boolean isAgotada() { return getDisponibles() == 0; }
}
