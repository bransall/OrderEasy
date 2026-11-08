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

    /**
     * Si un usuario con este rol puede entrar al módulo indicado.
     * Cada empleado entra solo a su módulo; el admin puede entrar a todos (cocina, mesero y administración).
     */
    public boolean puedeOperarComo(Rol modulo) {
        return modulo != null && (this == modulo || this == ADMIN);
    }
}
