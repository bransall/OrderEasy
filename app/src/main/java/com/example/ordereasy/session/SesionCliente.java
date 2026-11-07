package com.example.ordereasy.session;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Visita activa del cliente, guardada en el teléfono.
 * Al reabrir la app, si hay una visita guardada se vuelve directo al seguimiento.
 */
public class SesionCliente {

    private static final String ARCHIVO = "sesion_cliente";
    private static final String CLAVE_VISITA = "visitaId";
    private static final String CLAVE_MESA = "mesaNumero";

    private final SharedPreferences prefs;

    public SesionCliente(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE);
    }

    public void guardarVisita(String visitaId, int mesaNumero) {
        prefs.edit().putString(CLAVE_VISITA, visitaId).putInt(CLAVE_MESA, mesaNumero).apply();
    }

    public boolean hayVisita() {
        return getVisitaId() != null;
    }

    /** ID de la visita activa, o null. */
    public String getVisitaId() {
        return prefs.getString(CLAVE_VISITA, null);
    }

    /** Número de la mesa, o -1 si no hay visita. */
    public int getMesaNumero() {
        return prefs.getInt(CLAVE_MESA, -1);
    }

    public void limpiar() {
        prefs.edit().clear().apply();
    }
}
