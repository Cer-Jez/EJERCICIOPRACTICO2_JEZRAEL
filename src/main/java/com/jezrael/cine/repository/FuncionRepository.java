package com.jezrael.cine.repository;

import com.jezrael.cine.domain.Funcion;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Todas las consultas de cartelera repiten el criterio de visibilidad:
 * función activa, película activa y fecha futura (f.fechaHora > :ahora).
 */
public interface FuncionRepository extends JpaRepository<Funcion, Long> {

    List<Funcion> findAllByOrderByFechaHoraDesc();

    List<Funcion> findByPeliculaIdOrderByFechaHoraDesc(Long peliculaId);

    boolean existsBySalaAndFechaHora(String sala, LocalDateTime fechaHora);

    boolean existsBySalaAndFechaHoraAndIdNot(String sala, LocalDateTime fechaHora, Long id);

    /** Cartelera base, sin filtros adicionales. */
    @Query("""
            select f from Funcion f join fetch f.pelicula p
            where f.activa = true and p.activa = true and f.fechaHora > :ahora
            order by f.fechaHora asc""")
    List<Funcion> buscarCartelera(@Param("ahora") LocalDateTime ahora);

    /** Consulta 1: rango de fechas [desde, hasta). */
    @Query("""
            select f from Funcion f join fetch f.pelicula p
            where f.activa = true and p.activa = true and f.fechaHora > :ahora
              and f.fechaHora >= :desde and f.fechaHora < :hasta
            order by f.fechaHora asc""")
    List<Funcion> buscarCarteleraPorRangoFechas(@Param("ahora") LocalDateTime ahora,
                                                @Param("desde") LocalDateTime desde,
                                                @Param("hasta") LocalDateTime hasta);

    /** Consulta 2: género exacto, sin distinguir mayúsculas. */
    @Query("""
            select f from Funcion f join fetch f.pelicula p
            where f.activa = true and p.activa = true and f.fechaHora > :ahora
              and lower(p.genero) = lower(:genero)
            order by f.fechaHora asc""")
    List<Funcion> buscarCarteleraPorGenero(@Param("ahora") LocalDateTime ahora,
                                           @Param("genero") String genero);

    /** Consulta 3: coincidencia parcial en el título. */
    @Query("""
            select f from Funcion f join fetch f.pelicula p
            where f.activa = true and p.activa = true and f.fechaHora > :ahora
              and lower(p.titulo) like lower(concat('%', :titulo, '%'))
            order by f.fechaHora asc""")
    List<Funcion> buscarCarteleraPorTitulo(@Param("ahora") LocalDateTime ahora,
                                           @Param("titulo") String titulo);

    /**
     * Bloquea la fila de la función (SELECT ... FOR UPDATE) hasta el fin de la transacción.
     * Serializa las reservas y las ediciones de capacidad sobre una misma función.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from Funcion f where f.id = :id")
    Optional<Funcion> bloquearPorId(@Param("id") Long id);
}
