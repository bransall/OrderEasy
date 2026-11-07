package com.example.ordereasy.data.model;

import com.google.firebase.firestore.DocumentId;

/**
 * Producto del menú. Documento: productos/{id}.
 * Los precios se guardan en centavos (625 = $6.25) para evitar errores de redondeo.
 */
public class Producto {

    @DocumentId
    private String id;
    private String nombre;
    private String descripcion;
    private long precioCentavos;
    private String categoriaId;
    /** Copia del nombre de la categoría, para mostrar "Platos fuertes · $6.25" sin otra consulta. */
    private String categoriaNombre;
    /** URL de la foto en Cloudinary, o null si no tiene. */
    private String fotoUrl;
    private boolean disponible = true;

    public Producto() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public long getPrecioCentavos() { return precioCentavos; }
    public void setPrecioCentavos(long precioCentavos) { this.precioCentavos = precioCentavos; }

    public String getCategoriaId() { return categoriaId; }
    public void setCategoriaId(String categoriaId) { this.categoriaId = categoriaId; }

    public String getCategoriaNombre() { return categoriaNombre; }
    public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }

    public String getFotoUrl() { return fotoUrl; }
    public void setFotoUrl(String fotoUrl) { this.fotoUrl = fotoUrl; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
}
