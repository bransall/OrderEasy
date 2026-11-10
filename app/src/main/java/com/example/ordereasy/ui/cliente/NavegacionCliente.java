package com.example.ordereasy.ui.cliente;

import android.app.Activity;
import android.content.Intent;

/** Rutas del flujo del cliente. */
public final class NavegacionCliente {

    static final String EXTRA_CATEGORIA_ID = "categoriaId";
    static final String EXTRA_CATEGORIA_NOMBRE = "categoriaNombre";
    static final String EXTRA_PRODUCTO_ID = "productoId";

    private NavegacionCliente() {
    }

    /** Desde "Soy cliente": si ya tiene visita, al seguimiento; si no, a la bienvenida. */
    public static void entrar(Activity desde, boolean tieneVisita) {
        desde.startActivity(new Intent(desde, tieneVisita ? SeguimientoActivity.class : BienvenidaActivity.class));
    }

    /**
     * Menú como pantalla base del cliente: se cierran inicio, bienvenida y registro, así "atrás"
     * no vuelve a registrar la mesa.
     */
    static void abrirMenuComoInicio(Activity desde) {
        Intent intent = new Intent(desde, CategoriasActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        desde.startActivity(intent);
    }

    static void abrirCarrito(Activity desde) {
        desde.startActivity(new Intent(desde, CarritoActivity.class));
    }

    /** Seguimiento encima del menú: "atrás" vuelve al menú. */
    static void abrirSeguimiento(Activity desde) {
        Intent intent = new Intent(desde, SeguimientoActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        desde.startActivity(intent);
    }
}
