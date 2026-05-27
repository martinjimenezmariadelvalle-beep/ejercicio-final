package com.ejerciciofinal.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PreguntaResponseDTO {

    private Long id;
    private String enunciado;
    private String respuesta;
    private TematicaDTO tematica;
    private String fechaCreacion;
    private String tipo;
    private String tipoDescripcion;

    private Boolean verdaderoCorrecto;

    private String opciones;

    private String opcionCorrecta;

    private String opcionesCorrectas;
}
