package com.jezrael.cine.repository;

import com.jezrael.cine.domain.Pelicula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PeliculaRepository extends JpaRepository<Pelicula, Long> {

    List<Pelicula> findAllByOrderByTituloAsc();

    List<Pelicula> findByActivaTrueOrderByTituloAsc();

    /** Géneros para el filtro de la cartelera: solo películas activas. */
    @Query("select distinct p.genero from Pelicula p where p.activa = true order by p.genero")
    List<String> listarGenerosActivos();
}
