package com.ejerciciofinal.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("SU")
public class PreguntaSeleccionUnica extends Pregunta {

    @Column(length = 1000)
    private String opciones;

    private String opcionCorrecta;

    public PreguntaSeleccionUnica() {}

    public PreguntaSeleccionUnica(String enunciado, String respuesta, Tematica tematica,
                                   String opciones, String opcionCorrecta) {
        super(enunciado, respuesta, tematica);
        this.opciones = opciones;
        this.opcionCorrecta = opcionCorrecta;
    }

    public String getOpciones() { return opciones; }
    public void setOpciones(String opciones) { this.opciones = opciones; }
    public String getOpcionCorrecta() { return opcionCorrecta; }
    public void setOpcionCorrecta(String opcionCorrecta) { this.opcionCorrecta = opcionCorrecta; }

    public String[] getOpcionesList() {
        return opciones != null ? opciones.split("\\|") : new String[0];
    }
}
