package com.jezrael.cine;

import com.jezrael.cine.dto.FuncionForm;
import com.jezrael.cine.dto.PeliculaForm;
import com.jezrael.cine.dto.ReservaForm;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/** Límites de SMALLINT UNSIGNED (0..65535) en los formularios, sin base de datos. */
class ValidacionLimitesTest {

    private final Validator validador = Validation.buildDefaultValidatorFactory().getValidator();

    private FuncionForm funcion(int capacidad) {
        FuncionForm f = new FuncionForm();
        f.setPeliculaId(1L);
        f.setSala("Sala X");
        f.setFechaHora(LocalDateTime.now().plusDays(1));
        f.setPrecio(new BigDecimal("1000"));
        f.setCapacidad(capacidad);
        return f;
    }

    private PeliculaForm pelicula(int duracion) {
        PeliculaForm p = new PeliculaForm();
        p.setTitulo("T");
        p.setGenero("G");
        p.setSinopsis("S");
        p.setDuracionMin(duracion);
        return p;
    }

    private ReservaForm reserva(int cantidad) {
        ReservaForm r = new ReservaForm();
        r.setFuncionId(1L);
        r.setCantidad(cantidad);
        return r;
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 32767, 32768, 65535})
    void capacidadDentroDelRangoEsValida(int valor) {
        assertTrue(validador.validate(funcion(valor)).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 32768, 65535})
    void duracionYCantidadDentroDelRangoSonValidas(int valor) {
        assertTrue(validador.validate(pelicula(valor)).isEmpty());
        assertTrue(validador.validate(reserva(valor)).isEmpty());
    }

    @Test
    void capacidad65536SeRechazaConMensaje() {
        var errores = validador.validate(funcion(65536));
        assertEquals(1, errores.size());
        assertEquals("Máximo 65535", errores.iterator().next().getMessage());
    }

    @Test
    void duracionYCantidad65536SeRechazanConMensaje() {
        assertEquals("Máximo 65535 minutos", mensajes(validador.validate(pelicula(65536))));
        assertEquals("La cantidad máxima por reserva es 65535", mensajes(validador.validate(reserva(65536))));
    }

    @Test
    void cerosYNegativosSeRechazan() {
        assertFalse(validador.validate(funcion(0)).isEmpty());
        assertFalse(validador.validate(pelicula(0)).isEmpty());
        assertFalse(validador.validate(reserva(0)).isEmpty());
        assertFalse(validador.validate(reserva(-1)).isEmpty());
    }

    private <T> String mensajes(Set<jakarta.validation.ConstraintViolation<T>> errores) {
        return errores.stream().map(e -> e.getMessage()).collect(Collectors.joining("|"));
    }
}
