package com.example.ordereasy.domain.reglas;

import com.example.ordereasy.data.model.Mesa;

/** Reglas para ocupar una mesa. */
public final class ReglasMesa {

    private ReglasMesa() {
    }

    /**
     * @param mesa la mesa leída de Firestore, o null si no existe
     */
    public static DisponibilidadMesa evaluar(Mesa mesa, long ahoraMillis) {
        if (mesa == null) {
            return DisponibilidadMesa.NO_EXISTE;
        }
        if (mesa.estaLibre()) {
            return DisponibilidadMesa.DISPONIBLE;
        }
        if (mesa.estaAbandonada(ahoraMillis)) {
            return DisponibilidadMesa.ABANDONADA;
        }
        return DisponibilidadMesa.OCUPADA;
    }
}
