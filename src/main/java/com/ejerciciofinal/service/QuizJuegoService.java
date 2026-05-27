package com.ejerciciofinal.service;

import com.ejerciciofinal.model.Pregunta;
import com.ejerciciofinal.model.PreguntaSeleccionUnica;
import com.ejerciciofinal.model.PreguntaVerdaderoFalso;
import com.ejerciciofinal.repository.PreguntaRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class QuizJuegoService {

    private final PreguntaRepository preguntaRepository;

    public QuizJuegoService(PreguntaRepository preguntaRepository) {
        this.preguntaRepository = preguntaRepository;
    }

    public List<Pregunta> obtenerPreguntasAleatorias() {
        List<Pregunta> todas = preguntaRepository.findAll();
        List<Pregunta> seleccionadas = new ArrayList<>();
        for (Pregunta p : todas) {
            if (p instanceof PreguntaSeleccionUnica || p instanceof PreguntaVerdaderoFalso) {
                seleccionadas.add(p);
            }
        }
        Collections.shuffle(seleccionadas);
        return seleccionadas;
    }

    public String[] getOpciones(Pregunta pregunta) {
        if (pregunta instanceof PreguntaSeleccionUnica su) {
            return su.getOpcionesList();
        } else if (pregunta instanceof PreguntaVerdaderoFalso) {
            return new String[]{"Verdadero", "Falso"};
        }
        return new String[0];
    }

    public boolean esCorrecta(Pregunta pregunta, String respuesta) {
        if (pregunta instanceof PreguntaSeleccionUnica su) {
            return su.getOpcionCorrecta().equals(respuesta);
        } else if (pregunta instanceof PreguntaVerdaderoFalso vf) {
            boolean respuestaBool = "Verdadero".equals(respuesta);
            return vf.getVerdaderoCorrecto() != null && vf.getVerdaderoCorrecto() == respuestaBool;
        }
        return false;
    }
}
