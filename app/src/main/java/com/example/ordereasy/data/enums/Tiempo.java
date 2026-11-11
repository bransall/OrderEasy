package com.example.ordereasy.data.enums;

/**
 * Tiempo del servicio al que pertenece una orden. Al confirmar, el pedido del cliente se divide en
 * una orden por tiempo, para que la cocina saque primero lo que se sirve primero:
 * PRIMERO (entradas y las bebidas "antes de la comida"), FUERTE (platos fuertes) y POSTRE.
 * Cada orden se prepara, se marca lista y se entrega por separado.
 */
public enum Tiempo {
    PRIMERO("Primer tiempo", "1er tiempo"),
    FUERTE("Plato fuerte", "Plato fuerte"),
    POSTRE("Postre", "Postre");

    private final String etiqueta;
    private final String etiquetaCorta;

    Tiempo(String etiqueta, String etiquetaCorta) {
        this.etiqueta = etiqueta;
        this.etiquetaCorta = etiquetaCorta;
    }

    /** "Primer tiempo" */
    public String getEtiqueta() {
        return etiqueta;
    }

    /** "1er tiempo" (chips y tarjetas) */
    public String getEtiquetaCorta() {
        return etiquetaCorta;
    }
}
