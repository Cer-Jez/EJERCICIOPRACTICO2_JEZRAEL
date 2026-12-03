package com.jezrael.cine.serviceimpl;

import com.jezrael.cine.domain.Funcion;
import com.jezrael.cine.domain.Reserva;
import com.jezrael.cine.domain.Usuario;
import com.jezrael.cine.exception.RecursoNoEncontradoException;
import com.jezrael.cine.exception.ReglaNegocioException;
import com.jezrael.cine.repository.FuncionRepository;
import com.jezrael.cine.repository.ReservaRepository;
import com.jezrael.cine.repository.UsuarioRepository;
import com.jezrael.cine.service.ReservaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservaServiceImpl implements ReservaService {

    private final ReservaRepository reservaRepo;
    private final FuncionRepository funcionRepo;
    private final UsuarioRepository usuarioRepo;

    public ReservaServiceImpl(ReservaRepository reservaRepo, FuncionRepository funcionRepo,
                              UsuarioRepository usuarioRepo) {
        this.reservaRepo = reservaRepo;
        this.funcionRepo = funcionRepo;
        this.usuarioRepo = usuarioRepo;
    }

    /**
     * Control de capacidad. La primera sentencia de la transacción bloquea la fila de la función
     * (SELECT ... FOR UPDATE), así que dos solicitudes por la misma función se ejecutan una detrás de otra.
     * READ_COMMITTED garantiza que, ya con el bloqueo, la suma de confirmadas vea lo que la otra transacción
     * acaba de confirmar (con REPEATABLE READ podría leer una versión anterior).
     */
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Reserva reservar(String emailUsuario, Long funcionId, int cantidad) {
        if (cantidad <= 0) {
            throw new ReglaNegocioException("La cantidad de entradas debe ser mayor que cero");
        }
        Funcion funcion = funcionRepo.bloquearPorId(funcionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Función no encontrada"));
        Usuario usuario = usuarioRepo.findByEmailIgnoreCase(emailUsuario)
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new ReglaNegocioException("Su cuenta no está disponible para reservar"));

        if (!funcion.isActiva() || !funcion.getPelicula().isActiva()
                || !funcion.getFechaHora().isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioException("La función no está disponible para reservas");
        }
        long confirmadas = reservaRepo.sumarConfirmadas(funcion.getId());
        long disponibles = funcion.getCapacidad() - confirmadas;
        if (cantidad > disponibles) {
            throw new ReglaNegocioException(disponibles <= 0
                    ? "La función está agotada"
                    : "Solo quedan " + disponibles + " entradas disponibles");
        }
        Reserva reserva = new Reserva();
        reserva.setUsuario(usuario);
        reserva.setFuncion(funcion);
        reserva.setCantidad(cantidad);
        reserva.setEstado(Reserva.CONFIRMADA);
        reserva.setFechaCreacion(LocalDateTime.now());
        return reservaRepo.save(reserva);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> listarDeUsuario(String emailUsuario) {
        return reservaRepo.findByUsuarioEmailIgnoreCaseOrderByFechaCreacionDesc(emailUsuario);
    }

    @Override
    @Transactional(readOnly = true)
    public Reserva obtenerPropia(Long reservaId, String emailUsuario) {
        return reservaRepo.findByIdAndUsuarioEmailIgnoreCase(reservaId, emailUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Reserva no encontrada"));
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Reserva cancelar(Long reservaId, String emailUsuario) {
        Reserva reserva = obtenerPropia(reservaId, emailUsuario);
        if (Reserva.CANCELADA.equals(reserva.getEstado())) {
            throw new ReglaNegocioException("La reserva ya estaba cancelada");
        }
        if (!reserva.getFuncion().getFechaHora().isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioException("No se puede cancelar: la función ya comenzó");
        }
        // La reserva se conserva con estado CANCELADA; al dejar de sumar como CONFIRMADA, el cupo queda liberado.
        reserva.setEstado(Reserva.CANCELADA);
        return reserva;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> listarDeFuncion(Long funcionId) {
        return reservaRepo.findByFuncionIdOrderByFechaCreacionDesc(funcionId);
    }
}
