package com.ejerciciofinal.dto;

import com.ejerciciofinal.model.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class PreguntaMapper {

    public static PreguntaResponseDTO toResponseDTO(Pregunta pregunta) {
        var dto = PreguntaResponseDTO.builder()
                .id(pregunta.getId())
                .enunciado(pregunta.getEnunciado())
                .respuesta(pregunta.getRespuesta())
                .tipo(pregunta.getTipo())
                .tipoDescripcion(pregunta.getTipoDescripcion())
                .fechaCreacion(pregunta.getFechaCreacion() != null
                        ? pregunta.getFechaCreacion().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        : null);

        if (pregunta.getTematica() != null) {
            dto.tematica(TematicaDTO.builder()
                    .id(pregunta.getTematica().getId())
                    .nombre(pregunta.getTematica().getNombre())
                    .build());
        }

        if (pregunta instanceof PreguntaVerdaderoFalso vf) {
            dto.verdaderoCorrecto(vf.getVerdaderoCorrecto());
        } else if (pregunta instanceof PreguntaSeleccionUnica su) {
            dto.opciones(su.getOpciones());
            dto.opcionCorrecta(su.getOpcionCorrecta());
        } else if (pregunta instanceof PreguntaSeleccionMultiple sm) {
            dto.opciones(sm.getOpciones());
            dto.opcionesCorrectas(sm.getOpcionesCorrectas());
        }

        return dto.build();
    }

    public static Pregunta toEntity(PreguntaRequestDTO dto) {
        Pregunta pregunta;
        switch (dto.getTipo()) {
            case "VF" -> {
                var vf = new PreguntaVerdaderoFalso();
                vf.setVerdaderoCorrecto(dto.getVerdaderoCorrecto());
                pregunta = vf;
            }
            case "SU" -> {
                var su = new PreguntaSeleccionUnica();
                su.setOpciones(dto.getOpciones());
                su.setOpcionCorrecta(dto.getOpcionCorrecta());
                pregunta = su;
            }
            case "SM" -> {
                var sm = new PreguntaSeleccionMultiple();
                sm.setOpciones(dto.getOpciones());
                sm.setOpcionesCorrectas(dto.getOpcionesCorrectas());
                pregunta = sm;
            }
            default -> throw new IllegalArgumentException("Tipo no válido: " + dto.getTipo());
        }
        pregunta.setEnunciado(dto.getEnunciado());
        pregunta.setRespuesta(dto.getRespuesta());
        pregunta.setFechaCreacion(LocalDate.now());
        return pregunta;
    }
}
