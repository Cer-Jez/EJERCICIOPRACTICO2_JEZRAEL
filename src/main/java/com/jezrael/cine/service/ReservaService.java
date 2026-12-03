package com.jezrael.cine.service;

import com.jezrael.cine.domain.Reserva;

import java.util.List;

public interface ReservaService {

    Reserva reservar(String emailUsuario, Long funcionId, int cantidad);

    List<Reserva> listarDeUsuario(String emailUsuario);

    /** Devuelve la reserva solo si es del usuario; si no, lanza RecursoNoEncontradoException. */
    Reserva obtenerPropia(Long reservaId, String emailUsuario);

    Reserva cancelar(Long reservaId, String emailUsuario);

    List<Reserva> listarDeFuncion(Long funcionId);
}
