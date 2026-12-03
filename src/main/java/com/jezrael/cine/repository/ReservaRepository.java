package com.jezrael.cine.repository;

import com.jezrael.cine.domain.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    /** Entradas confirmadas de una función (las CANCELADAS no cuentan: liberan el cupo). */
    @Query("select coalesce(sum(r.cantidad), 0) from Reserva r where r.funcion.id = :funcionId and r.estado = 'CONFIRMADA'")
    long sumarConfirmadas(@Param("funcionId") Long funcionId);

    List<Reserva> findByUsuarioEmailIgnoreCaseOrderByFechaCreacionDesc(String email);

    /** Titularidad: solo devuelve la reserva si pertenece al usuario indicado. */
    Optional<Reserva> findByIdAndUsuarioEmailIgnoreCase(Long id, String email);

    List<Reserva> findByFuncionIdOrderByFechaCreacionDesc(Long funcionId);
}
