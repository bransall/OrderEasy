package com.example.ordereasy.data.enums;

/**
 * Estado de la visita de un cliente a una mesa.
 * ACTIVA: el cliente está en la mesa y puede pedir.
 * CUENTA_PEDIDA: ya no pide más; espera a que el mesero o el admin le cobre. La mesa sigue ocupada.
 * CERRADA: se cobró la cuenta (con forma de pago) y la mesa quedó libre.
 * CANCELADA: terminó sin consumo (no se le entregó nada), sin pasar por caja.
 */
public enum EstadoVisita {
    ACTIVA,
    CUENTA_PEDIDA,
    CERRADA,
    CANCELADA;

    /** La visita ya terminó y la mesa quedó libre. */
    public boolean esFinal() {
        return this == CERRADA || this == CANCELADA;
    }
}
