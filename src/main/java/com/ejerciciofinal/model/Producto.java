package com.ejerciciofinal.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "{producto.nombre.obligatorio}")
    @Column(nullable = false)
    private String nombre;

    @NotBlank(message = "{producto.descripcion.obligatorio}")
    @Column(nullable = false)
    private String descripcion;

    @NotNull(message = "{producto.precio.obligatorio}")
    @DecimalMin(value = "0.01", message = "{producto.precio.minimo}")
    @Column(nullable = false)
    private Double precio;

    public Producto() {}

    public Producto(String nombre, String descripcion, Double precio) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Double getPrecio() { return precio; }
    public void setPrecio(Double precio) { this.precio = precio; }
}
