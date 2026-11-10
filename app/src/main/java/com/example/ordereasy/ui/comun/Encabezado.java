package com.example.ordereasy.ui.comun;

import android.view.View;

import androidx.annotation.ColorRes;
import androidx.core.content.ContextCompat;

import com.example.ordereasy.databinding.ViewEncabezadoBinding;

/** Configura el encabezado de color (view_encabezado.xml) de cada pantalla. */
public final class Encabezado {

    private Encabezado() {
    }

    public static void configurar(ViewEncabezadoBinding barra, String titulo, @ColorRes int color,
                                  View.OnClickListener alVolver, View.OnClickListener alSalir) {
        barra.getRoot().setBackgroundColor(ContextCompat.getColor(barra.getRoot().getContext(), color));
        barra.tituloEncabezado.setText(titulo);
        barra.btnVolver.setVisibility(alVolver == null ? View.GONE : View.VISIBLE);
        barra.btnVolver.setOnClickListener(alVolver);
        barra.btnSalir.setVisibility(alSalir == null ? View.GONE : View.VISIBLE);
        barra.btnSalir.setOnClickListener(alSalir);
    }

    /** Muestra "Pedido · N" a la derecha (pantallas del menú del cliente). */
    public static void mostrarCarrito(ViewEncabezadoBinding barra, int unidades, View.OnClickListener alTocar) {
        barra.btnCarrito.setVisibility(View.VISIBLE);
        barra.btnCarrito.setText(barra.getRoot().getContext()
                .getString(com.example.ordereasy.R.string.menu_carrito, unidades));
        barra.btnCarrito.setOnClickListener(alTocar);
    }
}
