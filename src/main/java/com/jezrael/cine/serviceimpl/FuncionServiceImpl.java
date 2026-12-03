package com.jezrael.cine.serviceimpl;

import com.jezrael.cine.domain.Funcion;
import com.jezrael.cine.domain.Pelicula;
import com.jezrael.cine.dto.FiltroCartelera;
import com.jezrael.cine.dto.FuncionDisponible;
import com.jezrael.cine.dto.FuncionForm;
import com.jezrael.cine.exception.RecursoNoEncontradoException;
import com.jezrael.cine.exception.ReglaNegocioException;
import com.jezrael.cine.repository.FuncionRepository;
import com.jezrael.cine.repository.PeliculaRepository;
import com.jezrael.cine.repository.ReservaRepository;
import com.jezrael.cine.service.FuncionService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class FuncionServiceImpl implements FuncionService {

    private static final LocalDateTime FIN_DE_LOS_TIEMPOS = LocalDateTime.of(2999, 12, 31, 23, 59);

    private final FuncionRepository funcionRepo;
    private final PeliculaRepository peliculaRepo;
    private final ReservaRepository reservaRepo;

    public FuncionServiceImpl(FuncionRepository funcionRepo, PeliculaRepository peliculaRepo,
                              ReservaRepository reservaRepo) {
        this.funcionRepo = funcionRepo;
        this.peliculaRepo = peliculaRepo;
        this.reservaRepo = reservaRepo;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FuncionDisponible> listarTodas() {
        return conOcupacion(funcionRepo.findAllByOrderByFechaHoraDesc());
    }

    @Override
    @Transactional(readOnly = true)
    public Funcion obtener(Long id) {
        return funcionRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Función no encontrada"));
    }

    @Override
    @Transactional(readOnly = true)
    public FuncionDisponible obtenerConOcupacion(Long id) {
        Funcion f = obtener(id);
        return new FuncionDisponible(f, reservaRepo.sumarConfirmadas(f.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public FuncionForm formularioDe(Long id) {
        Funcion f = obtener(id);
        FuncionForm form = new FuncionForm();
        form.setId(f.getId());
        form.setPeliculaId(f.getPelicula().getId());
        form.setSala(f.getSala());
        form.setFechaHora(f.getFechaHora());
        form.setPrecio(f.getPrecio());
        form.setCapacidad(f.getCapacidad());
        form.setActiva(f.isActiva());
        return form;
    }

    /**
     * READ_COMMITTED + bloqueo de la fila de la función: la comprobación "capacidad >= entradas confirmadas"
     * no puede cruzarse con una reserva concurrente sobre la misma función.
     */
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Funcion guardar(FuncionForm form) {
        String sala = form.getSala().trim();
        Pelicula pelicula = peliculaRepo.findById(form.getPeliculaId())
                .orElseThrow(() -> new ReglaNegocioException("peliculaId", "Película inválida"));
        LocalDateTime ahora = LocalDateTime.now();

        Funcion f;
        if (form.getId() == null) {
            if (!pelicula.isActiva()) {
                throw new ReglaNegocioException("peliculaId", "No se pueden programar funciones de una película inactiva");
            }
            if (!form.getFechaHora().isAfter(ahora)) {
                throw new ReglaNegocioException("fechaHora", "La fecha y hora deben ser futuras");
            }
            if (funcionRepo.existsBySalaAndFechaHora(sala, form.getFechaHora())) {
                throw new ReglaNegocioException("fechaHora", "Ya existe una función en esa sala y horario");
            }
            f = new Funcion();
        } else {
            f = funcionRepo.bloquearPorId(form.getId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Función no encontrada"));
            boolean cambioFecha = !f.getFechaHora().equals(form.getFechaHora());
            if (cambioFecha && !form.getFechaHora().isAfter(ahora)) {
                throw new ReglaNegocioException("fechaHora", "La nueva fecha y hora deben ser futuras");
            }
            if (funcionRepo.existsBySalaAndFechaHoraAndIdNot(sala, form.getFechaHora(), f.getId())) {
                throw new ReglaNegocioException("fechaHora", "Ya existe una función en esa sala y horario");
            }
            if (!f.getPelicula().getId().equals(pelicula.getId()) && !pelicula.isActiva()) {
                throw new ReglaNegocioException("peliculaId", "No se puede asignar una película inactiva");
            }
            long confirmadas = reservaRepo.sumarConfirmadas(f.getId());
            if (form.getCapacidad() < confirmadas) {
                throw new ReglaNegocioException("capacidad",
                        "La capacidad no puede ser menor que las " + confirmadas + " entradas ya confirmadas");
            }
        }
        f.setPelicula(pelicula);
        f.setSala(sala);
        f.setFechaHora(form.getFechaHora());
        f.setPrecio(form.getPrecio());
        f.setCapacidad(form.getCapacidad());
        f.setActiva(form.isActiva());
        try {
            return funcionRepo.saveAndFlush(f);
        } catch (DataIntegrityViolationException e) {
            // Solo la restricción UNIQUE (sala, fecha_hora) justifica ese mensaje; otro rechazo de MySQL no.
            String causa = String.valueOf(e.getMostSpecificCause().getMessage());
            if (causa.contains("Duplicate entry")) {
                throw new ReglaNegocioException("fechaHora", "Ya existe una función en esa sala y horario");
            }
            throw new ReglaNegocioException("No se pudo guardar la función: MySQL rechazó los datos ("
                    + e.getMostSpecificCause().getClass().getSimpleName() + ")");
        }
    }

    @Override
    @Transactional
    public Funcion cambiarEstado(Long id, boolean activa) {
        // Solo se marca como inactiva: las reservas históricas de la función se conservan.
        Funcion f = obtener(id);
        f.setActiva(activa);
        return f;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FuncionDisponible> consultarCartelera(FiltroCartelera filtro) {
        LocalDateTime ahora = LocalDateTime.now();
        List<Funcion> resultado = funcionRepo.buscarCartelera(ahora);

        if (filtro.getDesde() != null || filtro.getHasta() != null) {
            LocalDateTime desde = filtro.getDesde() != null ? filtro.getDesde().atStartOfDay() : ahora;
            LocalDateTime hasta = filtro.getHasta() != null
                    ? filtro.getHasta().plusDays(1).atStartOfDay() : FIN_DE_LOS_TIEMPOS;
            resultado = interseccion(resultado, funcionRepo.buscarCarteleraPorRangoFechas(ahora, desde, hasta));
        }
        if (filtro.getGenero() != null && !filtro.getGenero().isBlank()) {
            resultado = interseccion(resultado, funcionRepo.buscarCarteleraPorGenero(ahora, filtro.getGenero().trim()));
        }
        if (filtro.getTitulo() != null && !filtro.getTitulo().isBlank()) {
            resultado = interseccion(resultado, funcionRepo.buscarCarteleraPorTitulo(ahora, filtro.getTitulo().trim()));
        }
        return conOcupacion(resultado);
    }

    /** Conserva, en el orden original, las funciones presentes en ambas listas (filtros combinados con AND). */
    private List<Funcion> interseccion(List<Funcion> base, List<Funcion> otra) {
        Set<Long> ids = new HashSet<>();
        otra.forEach(f -> ids.add(f.getId()));
        return base.stream().filter(f -> ids.contains(f.getId())).collect(Collectors.toList());
    }

    private List<FuncionDisponible> conOcupacion(List<Funcion> funciones) {
        return funciones.stream()
                .map(f -> new FuncionDisponible(f, reservaRepo.sumarConfirmadas(f.getId())))
                .collect(Collectors.toList());
    }
}
