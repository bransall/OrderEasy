package com.example.ordereasy.data.enums;

/** Cómo pagó el cliente la cuenta. Lo elige el mesero o el admin al cobrar. */
public enum FormaPago {
    EFECTIVO("Efectivo"),
    TARJETA("Tarjeta");

    private final String etiqueta;

    FormaPago(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
