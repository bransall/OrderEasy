package com.example.ordereasy.data.enums;

/**
 * Ciclo de vida de una orden.
 *
 * RECIBIDA ──(cocina)──► COCINANDO ──(cocina)──► LISTA ──(mesero)──► ENTREGADA
 *     └──(cliente termina la visita)──► CANCELADA
 *
 * Solo se avanza al estado siguiente: no se salta ni se retrocede.
 * Solo una orden RECIBIDA se puede cancelar.
 */
public enum EstadoOrden {
    RECIBIDA("Recibida"),
    COCINANDO("Cocinando"),
    LISTA("Lista"),
    ENTREGADA("Entregada"),
    CANCELADA("Cancelada");

    private final String etiqueta;

    EstadoOrden(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /** Texto del badge. */
    public String getEtiqueta() {
        return etiqueta;
    }

    /** Estado al que avanza normalmente, o null si ya es un estado final. */
    public EstadoOrden siguiente() {
        switch (this) {
            case RECIBIDA:
                return COCINANDO;
            case COCINANDO:
                return LISTA;
            case LISTA:
                return ENTREGADA;
            default:
                return null;
        }
    }

    /** Indica si la orden puede pasar de este estado a {@code nuevo}. */
    public boolean puedeCambiarA(EstadoOrden nuevo) {
        if (nuevo == null) {
            return false;
        }
        if (nuevo == CANCELADA) {
            return this == RECIBIDA;
        }
        return nuevo == siguiente();
    }

    /**
     * Rol del personal que puede llevar una orden a este estado.
     * Devuelve null para CANCELADA (la cancela el cliente al terminar su visita)
     * y para RECIBIDA (la crea el cliente).
     */
    public Rol rolResponsable() {
        switch (this) {
            case COCINANDO:
            case LISTA:
                return Rol.COCINA;
            case ENTREGADA:
                return Rol.MESERO;
            default:
                return null;
        }
    }

    /** Órdenes que la cocina ve en "Órdenes activas". */
    public boolean esPendienteEnCocina() {
        return this == RECIBIDA || this == COCINANDO;
    }

    /** Si existe una orden en este estado, el cliente no puede terminar su visita. */
    public boolean impideTerminarVisita() {
        return this == COCINANDO || this == LISTA;
    }

    public boolean esFinal() {
        return this == ENTREGADA || this == CANCELADA;
    }
}
