package com.jezrael.cine.service;

import com.jezrael.cine.domain.Funcion;
import com.jezrael.cine.dto.FiltroCartelera;
import com.jezrael.cine.dto.FuncionDisponible;
import com.jezrael.cine.dto.FuncionForm;

import java.util.List;

public interface FuncionService {

    List<FuncionDisponible> listarTodas();

    Funcion obtener(Long id);

    FuncionDisponible obtenerConOcupacion(Long id);

    FuncionForm formularioDe(Long id);

    Funcion guardar(FuncionForm form);

    Funcion cambiarEstado(Long id, boolean activa);

    /** Cartelera pública: funciones futuras y activas de películas activas, con filtros opcionales combinables. */
    List<FuncionDisponible> consultarCartelera(FiltroCartelera filtro);
}
