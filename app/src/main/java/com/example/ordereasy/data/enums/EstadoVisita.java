package com.example.ordereasy.data.enums;

/**
 * Estado de la visita de un cliente a una mesa.
 * ACTIVA: el cliente está en la mesa.
 * CERRADA: terminó la visita y se le entregó al menos un pedido.
 * CANCELADA: terminó la visita sin que se le entregara nada.
 */
public enum EstadoVisita {
    ACTIVA,
    CERRADA,
    CANCELADA;

    public boolean esFinal() {
        return this != ACTIVA;
    }
}
