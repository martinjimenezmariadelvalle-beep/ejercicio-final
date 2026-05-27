package com.ejerciciofinal.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("SM")
public class PreguntaSeleccionMultiple extends Pregunta {

    @Column(length = 1000)
    private String opciones;

    private String opcionesCorrectas;

    public PreguntaSeleccionMultiple() {}

    public PreguntaSeleccionMultiple(String enunciado, String respuesta, Tematica tematica,
                                      String opciones, String opcionesCorrectas) {
        super(enunciado, respuesta, tematica);
        this.opciones = opciones;
        this.opcionesCorrectas = opcionesCorrectas;
    }

    public String getOpciones() { return opciones; }
    public void setOpciones(String opciones) { this.opciones = opciones; }
    public String getOpcionesCorrectas() { return opcionesCorrectas; }
    public void setOpcionesCorrectas(String opcionesCorrectas) { this.opcionesCorrectas = opcionesCorrectas; }

    public String[] getOpcionesList() {
        return opciones != null ? opciones.split("\\|") : new String[0];
    }
}
