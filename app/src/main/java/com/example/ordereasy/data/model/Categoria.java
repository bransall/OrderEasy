package com.example.ordereasy.data.model;

import com.google.firebase.firestore.DocumentId;

/** Categoría del menú. Documento: categorias/{id}. */
public class Categoria {

    @DocumentId
    private String id;
    private String nombre;
    /** Posición en el menú (1, 2, 3...). */
    private int orden;
    /** Se actualiza al crear o borrar productos, para no tener que contarlos en cada carga. */
    private int cantidadProductos;

    public Categoria() {
    }

    public Categoria(String nombre, int orden) {
        this.nombre = nombre;
        this.orden = orden;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getOrden() { return orden; }
    public void setOrden(int orden) { this.orden = orden; }

    public int getCantidadProductos() { return cantidadProductos; }
    public void setCantidadProductos(int cantidadProductos) { this.cantidadProductos = cantidadProductos; }
}
