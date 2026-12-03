package com.jezrael.cine.serviceimpl;

import com.jezrael.cine.domain.Pelicula;
import com.jezrael.cine.dto.PeliculaForm;
import com.jezrael.cine.exception.RecursoNoEncontradoException;
import com.jezrael.cine.repository.PeliculaRepository;
import com.jezrael.cine.service.PeliculaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PeliculaServiceImpl implements PeliculaService {

    private final PeliculaRepository peliculaRepo;

    public PeliculaServiceImpl(PeliculaRepository peliculaRepo) {
        this.peliculaRepo = peliculaRepo;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pelicula> listar() {
        return peliculaRepo.findAllByOrderByTituloAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pelicula> listarActivas() {
        return peliculaRepo.findByActivaTrueOrderByTituloAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Pelicula obtener(Long id) {
        return peliculaRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Película no encontrada"));
    }

    @Override
    @Transactional(readOnly = true)
    public PeliculaForm formularioDe(Long id) {
        Pelicula p = obtener(id);
        PeliculaForm form = new PeliculaForm();
        form.setId(p.getId());
        form.setTitulo(p.getTitulo());
        form.setGenero(p.getGenero());
        form.setDuracionMin(p.getDuracionMin());
        form.setSinopsis(p.getSinopsis());
        form.setActiva(p.isActiva());
        return form;
    }

    @Override
    @Transactional
    public Pelicula guardar(PeliculaForm form) {
        Pelicula p = form.getId() == null ? new Pelicula() : obtener(form.getId());
        p.setTitulo(form.getTitulo().trim());
        p.setGenero(form.getGenero().trim());
        p.setDuracionMin(form.getDuracionMin());
        p.setSinopsis(form.getSinopsis().trim());
        p.setActiva(form.isActiva());
        return peliculaRepo.save(p);
    }

    @Override
    @Transactional
    public Pelicula cambiarEstado(Long id, boolean activa) {
        Pelicula p = obtener(id);
        p.setActiva(activa);
        return p;
    }
}
