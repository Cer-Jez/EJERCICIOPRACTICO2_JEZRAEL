package com.jezrael.cine;

import com.jezrael.cine.domain.Funcion;
import com.jezrael.cine.domain.Pelicula;
import com.jezrael.cine.domain.Reserva;
import com.jezrael.cine.domain.Usuario;
import com.jezrael.cine.exception.RecursoNoEncontradoException;
import com.jezrael.cine.exception.ReglaNegocioException;
import com.jezrael.cine.repository.FuncionRepository;
import com.jezrael.cine.repository.ReservaRepository;
import com.jezrael.cine.repository.UsuarioRepository;
import com.jezrael.cine.serviceimpl.ReservaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Reglas de negocio de las reservas, sin base de datos. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ReservaServiceImplTest {

    @Mock ReservaRepository reservaRepo;
    @Mock FuncionRepository funcionRepo;
    @Mock UsuarioRepository usuarioRepo;

    ReservaServiceImpl servicio;
    Funcion funcion;
    Usuario usuario;

    @BeforeEach
    void preparar() {
        servicio = new ReservaServiceImpl(reservaRepo, funcionRepo, usuarioRepo);
        Pelicula pelicula = new Pelicula();
        pelicula.setActiva(true);
        funcion = new Funcion();
        funcion.setId(1L);
        funcion.setPelicula(pelicula);
        funcion.setFechaHora(LocalDateTime.now().plusDays(3));
        funcion.setPrecio(new BigDecimal("3500"));
        funcion.setCapacidad(10);
        funcion.setActiva(true);
        usuario = new Usuario();
        usuario.setId(2L);
        usuario.setEmail("usuario@cine.example");
        usuario.setActivo(true);
        when(funcionRepo.bloquearPorId(1L)).thenReturn(Optional.of(funcion));
        when(usuarioRepo.findByEmailIgnoreCase("usuario@cine.example")).thenReturn(Optional.of(usuario));
        when(reservaRepo.sumarConfirmadas(1L)).thenReturn(0L);
        when(reservaRepo.save(any(Reserva.class))).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void rechazaCantidadCeroONegativa() {
        assertThrows(ReglaNegocioException.class, () -> servicio.reservar("usuario@cine.example", 1L, 0));
        assertThrows(ReglaNegocioException.class, () -> servicio.reservar("usuario@cine.example", 1L, -3));
        verify(reservaRepo, never()).save(any());
    }

    @Test
    void aceptaReservaDentroDelCupoYLaDejaConfirmada() {
        Reserva r = servicio.reservar("usuario@cine.example", 1L, 10);
        assertEquals(Reserva.CONFIRMADA, r.getEstado());
        assertEquals(10, r.getCantidad());
    }

    @Test
    void rechazaSiSuperaElCupoRestante() {
        when(reservaRepo.sumarConfirmadas(1L)).thenReturn(8L);
        ReglaNegocioException e = assertThrows(ReglaNegocioException.class,
                () -> servicio.reservar("usuario@cine.example", 1L, 3));
        assertTrue(e.getMessage().contains("2"));
        verify(reservaRepo, never()).save(any());
    }

    @Test
    void rechazaFuncionInactivaPeliculaInactivaOPasada() {
        funcion.setActiva(false);
        assertThrows(ReglaNegocioException.class, () -> servicio.reservar("usuario@cine.example", 1L, 1));
        funcion.setActiva(true);
        funcion.getPelicula().setActiva(false);
        assertThrows(ReglaNegocioException.class, () -> servicio.reservar("usuario@cine.example", 1L, 1));
        funcion.getPelicula().setActiva(true);
        funcion.setFechaHora(LocalDateTime.now().minusMinutes(1));
        assertThrows(ReglaNegocioException.class, () -> servicio.reservar("usuario@cine.example", 1L, 1));
    }

    @Test
    void cuentaDesactivadaNoPuedeReservar() {
        usuario.setActivo(false);
        assertThrows(ReglaNegocioException.class, () -> servicio.reservar("usuario@cine.example", 1L, 1));
    }

    @Test
    void cancelarConservaLaReservaConEstadoCancelada() {
        Reserva r = reservaConfirmada();
        when(reservaRepo.findByIdAndUsuarioEmailIgnoreCase(5L, "usuario@cine.example")).thenReturn(Optional.of(r));
        servicio.cancelar(5L, "usuario@cine.example");
        assertEquals(Reserva.CANCELADA, r.getEstado());
        verify(reservaRepo, never()).delete(any(Reserva.class));
    }

    @Test
    void noSePuedeCancelarUnaFuncionQueYaEmpezo() {
        funcion.setFechaHora(LocalDateTime.now().minusMinutes(5));
        Reserva r = reservaConfirmada();
        when(reservaRepo.findByIdAndUsuarioEmailIgnoreCase(5L, "usuario@cine.example")).thenReturn(Optional.of(r));
        assertThrows(ReglaNegocioException.class, () -> servicio.cancelar(5L, "usuario@cine.example"));
        assertEquals(Reserva.CONFIRMADA, r.getEstado());
    }

    @Test
    void reservaAjenaSeTrataComoNoEncontrada() {
        // La consulta filtra por titular: con otro correo no devuelve nada.
        when(reservaRepo.findByIdAndUsuarioEmailIgnoreCase(5L, "otro@cine.example")).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> servicio.obtenerPropia(5L, "otro@cine.example"));
        assertThrows(RecursoNoEncontradoException.class, () -> servicio.cancelar(5L, "otro@cine.example"));
    }

    private Reserva reservaConfirmada() {
        Reserva r = new Reserva();
        r.setId(5L);
        r.setUsuario(usuario);
        r.setFuncion(funcion);
        r.setCantidad(2);
        r.setEstado(Reserva.CONFIRMADA);
        return r;
    }
}
