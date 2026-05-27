package com.ejerciciofinal.service;

import com.ejerciciofinal.exceptions.TematicaNoEncontradaException;
import com.ejerciciofinal.model.Tematica;
import com.ejerciciofinal.repository.TematicaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TematicaService {

    private final TematicaRepository tematicaRepository;

    public TematicaService(TematicaRepository tematicaRepository) {
        this.tematicaRepository = tematicaRepository;
    }

    public List<Tematica> listarTodas() {
        return tematicaRepository.findAll();
    }

    public Tematica obtenerPorId(Long id) {
        return tematicaRepository.findById(id)
                .orElseThrow(() -> new TematicaNoEncontradaException(id));
    }

    public Tematica guardar(Tematica tematica) {
        return tematicaRepository.save(tematica);
    }
}
