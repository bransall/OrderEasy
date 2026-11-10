package com.example.ordereasy.ui.comun;

import android.app.Activity;
import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Android 15+ dibuja la app de borde a borde (detrás de la barra de estado y de navegación).
 * Esta clase agrega el relleno necesario para que nada quede tapado:
 * - con encabezado de color, el color cubre también la barra de estado;
 * - sin encabezado, el contenido empieza debajo de la barra de estado;
 * - abajo deja espacio para la barra de navegación o el teclado.
 */
public final class Bordes {

    private Bordes() {
    }

    /**
     * @param raiz       vista raíz del layout
     * @param encabezado encabezado de color, o null si la pantalla no tiene
     */
    public static void aplicar(Activity activity, View raiz, View encabezado) {
        int raizIzq = raiz.getPaddingLeft();
        int raizArriba = raiz.getPaddingTop();
        int raizDer = raiz.getPaddingRight();
        int raizAbajo = raiz.getPaddingBottom();
        int encArriba = encabezado == null ? 0 : encabezado.getPaddingTop();

        ViewCompat.setOnApplyWindowInsetsListener(raiz, (v, insets) -> {
            Insets barras = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets teclado = insets.getInsets(WindowInsetsCompat.Type.ime());
            if (encabezado != null) {
                encabezado.setPadding(encabezado.getPaddingLeft(), encArriba + barras.top,
                        encabezado.getPaddingRight(), encabezado.getPaddingBottom());
            }
            v.setPadding(raizIzq + barras.left,
                    encabezado == null ? raizArriba + barras.top : raizArriba,
                    raizDer + barras.right,
                    raizAbajo + Math.max(barras.bottom, teclado.bottom));
            return WindowInsetsCompat.CONSUMED;
        });

        // Íconos de la barra de estado: claros sobre el encabezado de color, oscuros sobre blanco.
        WindowCompat.getInsetsController(activity.getWindow(), activity.getWindow().getDecorView())
                .setAppearanceLightStatusBars(encabezado == null);
    }
}
