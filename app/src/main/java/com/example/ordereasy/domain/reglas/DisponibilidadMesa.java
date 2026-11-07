package com.example.ordereasy.domain.reglas;

/** Resultado de revisar si un cliente puede ocupar una mesa. */
public enum DisponibilidadMesa {
    /** Libre: se puede ocupar. */
    DISPONIBLE,
    /** Ocupada por una visita sin pedidos de hace 15 minutos o más: se puede ocupar. */
    ABANDONADA,
    /** Ocupada por una visita en curso: no se puede ocupar. */
    OCUPADA,
    /** No hay ninguna mesa con ese número. */
    NO_EXISTE;

    /** Lo que la pantalla de registro muestra como "✓ Mesa disponible". */
    public boolean sePuedeOcupar() {
        return this == DISPONIBLE || this == ABANDONADA;
    }
}
