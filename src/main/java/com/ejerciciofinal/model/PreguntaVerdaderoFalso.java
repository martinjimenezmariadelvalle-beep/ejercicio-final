package com.ejerciciofinal.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("VF")
public class PreguntaVerdaderoFalso extends Pregunta {

    private Boolean verdaderoCorrecto;

    public PreguntaVerdaderoFalso() {}

    public PreguntaVerdaderoFalso(String enunciado, String respuesta, Tematica tematica, Boolean verdaderoCorrecto) {
        super(enunciado, respuesta, tematica);
        this.verdaderoCorrecto = verdaderoCorrecto;
    }

    public Boolean getVerdaderoCorrecto() { return verdaderoCorrecto; }
    public void setVerdaderoCorrecto(Boolean verdaderoCorrecto) { this.verdaderoCorrecto = verdaderoCorrecto; }
}
