package com.example.ordereasy.data.model;

/**
 * Datos del restaurante que se muestran al cliente. Documento único: configuracion/restaurante.
 * La app se llama EasyOrder; aquí va el nombre del negocio que la usa ("Pupusería La Ceiba").
 */
public class DatosRestaurante {

    private String nombre;

    public DatosRestaurante() {
    }

    public DatosRestaurante(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}
