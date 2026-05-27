package com.ejerciciofinal.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo", discriminatorType = DiscriminatorType.STRING, length = 2)
public abstract class Pregunta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "{pregunta.enunciado.obligatorio}")
    @Size(max = 500, message = "{pregunta.enunciado.longitud}")
    @Column(nullable = false, length = 500)
    private String enunciado;

    @NotBlank(message = "{pregunta.respuesta.obligatorio}")
    @Size(max = 1000, message = "{pregunta.respuesta.longitud}")
    @Column(nullable = false, length = 1000)
    private String respuesta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tematica_id", nullable = false)
    private Tematica tematica;

    private LocalDate fechaCreacion;

    @Column(name = "tipo", insertable = false, updatable = false)
    private String tipo;

    public Pregunta() {
        this.fechaCreacion = LocalDate.now();
    }

    public Pregunta(String enunciado, String respuesta, Tematica tematica) {
        this.enunciado = enunciado;
        this.respuesta = respuesta;
        this.tematica = tematica;
        this.fechaCreacion = LocalDate.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEnunciado() { return enunciado; }
    public void setEnunciado(String enunciado) { this.enunciado = enunciado; }
    public String getRespuesta() { return respuesta; }
    public void setRespuesta(String respuesta) { this.respuesta = respuesta; }
    public Tematica getTematica() { return tematica; }
    public void setTematica(Tematica tematica) { this.tematica = tematica; }
    public LocalDate getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDate fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public String getTipo() { return tipo; }

    public String getFechaCreacionFormateada() {
        if (fechaCreacion == null) return "";
        return fechaCreacion.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    public String getTipoDescripcion() {
        if (tipo == null) return "";
        return switch (tipo) {
            case "VF" -> "Verdadero / Falso";
            case "SU" -> "Selección Única";
            case "SM" -> "Selección Múltiple";
            default -> tipo;
        };
    }
}
