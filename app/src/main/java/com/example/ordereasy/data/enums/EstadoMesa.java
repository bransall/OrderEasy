package com.example.ordereasy.data.enums;

public enum EstadoMesa {
    LIBRE("Libre"),
    OCUPADA("Ocupada");

    private final String etiqueta;

    EstadoMesa(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
