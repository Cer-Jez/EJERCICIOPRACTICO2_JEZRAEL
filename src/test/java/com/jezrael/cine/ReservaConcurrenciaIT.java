package com.jezrael.cine;

import com.jezrael.cine.dto.FuncionForm;
import com.jezrael.cine.dto.PeliculaForm;
import com.jezrael.cine.exception.ReglaNegocioException;
import com.jezrael.cine.service.FuncionService;
import com.jezrael.cine.service.PeliculaService;
import com.jezrael.cine.service.ReservaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Prueba de concurrencia contra MySQL real. Solo corre si CINE_IT_DB=true y las variables DB_* apuntan a una base
 * con cine.sql importado. Crea funciones temporales (sala "IT-...") y las elimina al terminar.
 */
@SpringBootTest
@EnabledIfEnvironmentVariable(named = "CINE_IT_DB", matches = "true")
class ReservaConcurrenciaIT {

    private static final String CORREO = "usuario@cine.example";

    @Autowired ReservaService reservaService;
    @Autowired FuncionService funcionService;
    @Autowired PeliculaService peliculaService;
    @Autowired JdbcTemplate jdbc;

    @Test
    void ultimoCupoLoGanaSoloUnaDeDosSolicitudes() throws Exception {
        for (int ronda = 0; ronda < 15; ronda++) {
            long funcionId = crearFuncion(1);
            try {
                int exitos = lanzarEnParalelo(funcionId, 2, 1);
                assertEquals(1, exitos, "Ronda " + ronda + ": debe ganar exactamente una solicitud");
                assertEquals(1, confirmadas(funcionId));
            } finally {
                borrarFuncion(funcionId);
            }
        }
    }

    @Test
    void diezSolicitudesNuncaSuperanLaCapacidad() throws Exception {
        long funcionId = crearFuncion(3);
        try {
            int exitos = lanzarEnParalelo(funcionId, 10, 1);
            assertEquals(3, exitos);
            assertEquals(3, confirmadas(funcionId));
        } finally {
            borrarFuncion(funcionId);
        }
    }

    @Test
    void cancelarLiberaElCupo() {
        long funcionId = crearFuncion(1);
        try {
            long reservaId = reservaService.reservar(CORREO, funcionId, 1).getId();
            try {
                reservaService.reservar(CORREO, funcionId, 1);
                throw new AssertionError("Debió rechazar: función agotada");
            } catch (ReglaNegocioException esperado) {
                // correcto
            }
            reservaService.cancelar(reservaId, CORREO);
            assertEquals(0, confirmadas(funcionId));
            reservaService.reservar(CORREO, funcionId, 1); // el cupo liberado se puede reservar de nuevo
            assertEquals(1, confirmadas(funcionId));
            Integer canceladas = jdbc.queryForObject(
                    "select count(*) from reserva where funcion_id = ? and estado = 'CANCELADA'", Integer.class, funcionId);
            assertEquals(1, canceladas);
        } finally {
            borrarFuncion(funcionId);
        }
    }

    @Test
    void capacidadSeGuardaEnLosLimitesDeSmallintUnsigned() {
        for (int capacidad : new int[]{32767, 32768, 65535}) {
            String sala = "IT-" + UUID.randomUUID().toString().substring(0, 8);
            FuncionForm form = new FuncionForm();
            form.setPeliculaId(1L);
            form.setSala(sala);
            form.setFechaHora(LocalDateTime.now().plusDays(40).withNano(0));
            form.setPrecio(new BigDecimal("1000"));
            form.setCapacidad(capacidad);
            Long id = funcionService.guardar(form).getId();
            try {
                assertEquals(capacidad, jdbc.queryForObject("select capacidad from funcion where id = ?", Integer.class, id));
                assertEquals(capacidad, funcionService.obtener(id).getCapacidad());
                if (capacidad == 65535) {
                    // cantidad 32768 y 65535 en una reserva: también superan el rango de SMALLINT con signo
                    reservaService.reservar(CORREO, id, 32768);
                    assertEquals(32768, confirmadas(id));
                    reservaService.reservar(CORREO, id, 32767);
                    assertEquals(65535, confirmadas(id));
                    assertEquals(32768, jdbc.queryForObject(
                            "select max(cantidad) from reserva where funcion_id = ?", Integer.class, id));
                }
            } finally {
                borrarFuncion(id);
            }
        }
    }

    @Test
    void duracionSeGuardaEnLosLimitesDeSmallintUnsigned() {
        for (int duracion : new int[]{32767, 32768, 65535}) {
            PeliculaForm form = new PeliculaForm();
            form.setTitulo("IT-" + UUID.randomUUID().toString().substring(0, 8));
            form.setGenero("Prueba");
            form.setSinopsis("Prueba de límites");
            form.setDuracionMin(duracion);
            Long id = peliculaService.guardar(form).getId();
            try {
                assertEquals(duracion, jdbc.queryForObject("select duracion_min from pelicula where id = ?", Integer.class, id));
                assertEquals(duracion, peliculaService.obtener(id).getDuracionMin());
            } finally {
                jdbc.update("delete from pelicula where id = ?", id);
            }
        }
    }

    private int lanzarEnParalelo(long funcionId, int hilos, int cantidad) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(hilos);
        CountDownLatch salida = new CountDownLatch(1);
        AtomicInteger exitos = new AtomicInteger();
        List<Future<?>> tareas = new ArrayList<>();
        for (int i = 0; i < hilos; i++) {
            tareas.add(pool.submit(() -> {
                salida.await();
                try {
                    reservaService.reservar(CORREO, funcionId, cantidad);
                    exitos.incrementAndGet();
                } catch (ReglaNegocioException agotada) {
                    // rechazo esperado cuando ya no hay cupo
                }
                return null;
            }));
        }
        salida.countDown();
        for (Future<?> t : tareas) {
            t.get(30, TimeUnit.SECONDS);
        }
        pool.shutdown();
        return exitos.get();
    }

    private long crearFuncion(int capacidad) {
        String sala = "IT-" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("insert into funcion (pelicula_id, sala, fecha_hora, precio, capacidad, activa) "
                + "values (1, ?, now() + interval 30 day, 1000, ?, true)", sala, capacidad);
        return jdbc.queryForObject("select id from funcion where sala = ?", Long.class, sala);
    }

    private long confirmadas(long funcionId) {
        return jdbc.queryForObject("select coalesce(sum(cantidad),0) from reserva where funcion_id = ? and estado = 'CONFIRMADA'",
                Long.class, funcionId);
    }

    private void borrarFuncion(long funcionId) {
        jdbc.update("delete from reserva where funcion_id = ?", funcionId);
        jdbc.update("delete from funcion where id = ?", funcionId);
    }
}
