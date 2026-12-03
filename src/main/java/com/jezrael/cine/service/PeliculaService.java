package com.jezrael.cine.service;

import com.jezrael.cine.domain.Pelicula;
import com.jezrael.cine.dto.PeliculaForm;

import java.util.List;

public interface PeliculaService {

    List<Pelicula> listar();

    List<Pelicula> listarActivas();

    Pelicula obtener(Long id);

    PeliculaForm formularioDe(Long id);

    Pelicula guardar(PeliculaForm form);

    Pelicula cambiarEstado(Long id, boolean activa);
}
