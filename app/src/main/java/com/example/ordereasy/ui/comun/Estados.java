package com.example.ordereasy.ui.comun;

import android.content.res.ColorStateList;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.core.content.ContextCompat;

import com.example.ordereasy.R;
import com.example.ordereasy.data.enums.EstadoOrden;

/** Colores de los badges de estado (Figma → Sistema de diseño → Badge/Estado). */
public final class Estados {

    private Estados() {
    }

    @ColorRes
    public static int fondo(EstadoOrden estado) {
        switch (estado) {
            case RECIBIDA:
                return R.color.estado_recibida;
            case COCINANDO:
                return R.color.estado_cocinando;
            case LISTA:
                return R.color.estado_lista;
            case ENTREGADA:
                return R.color.estado_entregada;
            default:
                return R.color.estado_cancelada;
        }
    }

    /** Recibida y Cocinando llevan texto negro; Lista y Entregada, blanco. */
    @ColorRes
    public static int texto(EstadoOrden estado) {
        switch (estado) {
            case LISTA:
            case ENTREGADA:
                return R.color.white;
            case CANCELADA:
                return R.color.texto_principal;
            default:
                return R.color.black;
        }
    }

    /** Pinta un badge (fondo bg_badge o bg_badge_pill) con el color y el texto del estado. */
    public static void pintarBadge(TextView badge, EstadoOrden estado) {
        badge.setText(estado.getEtiqueta());
        badge.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(badge.getContext(), fondo(estado))));
        badge.setTextColor(ContextCompat.getColor(badge.getContext(), texto(estado)));
    }
}
