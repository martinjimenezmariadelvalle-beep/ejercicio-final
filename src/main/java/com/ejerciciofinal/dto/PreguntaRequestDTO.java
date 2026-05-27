package com.ejerciciofinal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreguntaRequestDTO {

    @NotBlank(message = "El enunciado es obligatorio")
    @Size(max = 500, message = "El enunciado no puede superar los 500 caracteres")
    private String enunciado;

    @NotBlank(message = "La respuesta/explicación es obligatoria")
    @Size(max = 1000, message = "La respuesta no puede superar los 1000 caracteres")
    private String respuesta;

    @NotNull(message = "La temática es obligatoria")
    private Long tematicaId;

    @NotBlank(message = "El tipo de pregunta es obligatorio")
    private String tipo;

    private Boolean verdaderoCorrecto;

    private String opciones;

    private String opcionCorrecta;

    private String opcionesCorrectas;
}
