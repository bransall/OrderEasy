package com.example.ordereasy.data.enums;

/** Rol del personal del restaurante. Los clientes no tienen rol: entran de forma anónima. */
public enum Rol {
    COCINA("Cocina"),
    MESERO("Mesero"),
    ADMIN("Administración");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /** Texto para mostrar en pantalla (chips del login y de usuarios). */
    public String getEtiqueta() {
        return etiqueta;
    }
}
