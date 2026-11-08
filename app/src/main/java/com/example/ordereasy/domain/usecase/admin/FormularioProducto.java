package com.example.ordereasy.domain.usecase.admin;

/** Lo que el admin escribió en "Nuevo producto" / "Editar producto", tal cual viene de la pantalla. */
public class FormularioProducto {

    /** Null si es un producto nuevo. */
    public String id;
    public String nombre;
    public String descripcion;
    /** Como lo escribió el admin: "$6.25", "6.25" o "6,25". */
    public String precioTexto;
    public String categoriaId;
    public boolean disponible = true;
}
