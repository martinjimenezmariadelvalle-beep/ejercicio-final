package com.ejerciciofinal.service;

import com.ejerciciofinal.exceptions.PreguntaNoEncontradaException;
import com.ejerciciofinal.model.Pregunta;
import com.ejerciciofinal.repository.PreguntaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class PreguntaService {

    private final PreguntaRepository preguntaRepository;

    public PreguntaService(PreguntaRepository preguntaRepository) {
        this.preguntaRepository = preguntaRepository;
    }

    public Page<Pregunta> listarPaginado(Long tematicaId, String tipo, Pageable pageable) {
        String tipoParam = (tipo == null || tipo.isBlank()) ? null : tipo;
        Long tematicaParam = (tematicaId != null && tematicaId > 0) ? tematicaId : null;
        return preguntaRepository.buscarConFiltros(tematicaParam, tipoParam, pageable);
    }

    public Pregunta guardar(Pregunta pregunta) {
        return preguntaRepository.save(pregunta);
    }

    public Pregunta obtenerPorId(Long id) {
        return preguntaRepository.findById(id)
                .orElseThrow(() -> new PreguntaNoEncontradaException(id));
    }

    public void eliminar(Long id) {
        if (!preguntaRepository.existsById(id)) {
            throw new PreguntaNoEncontradaException(id);
        }
        preguntaRepository.deleteById(id);
    }
}
