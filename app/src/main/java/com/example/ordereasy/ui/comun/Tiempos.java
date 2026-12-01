package com.example.ordereasy.ui.comun;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.core.content.ContextCompat;

import com.example.ordereasy.R;
import com.example.ordereasy.data.enums.Tiempo;
import com.example.ordereasy.data.model.ItemOrden;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.domain.reglas.ReglasTiempos;

import java.util.Locale;
import java.util.Objects;

/** Etiqueta del tiempo del servicio y encabezados por categoría en las listas de productos. */
public final class Tiempos {

    private Tiempos() {
    }

    @ColorRes
    public static int color(Tiempo tiempo) {
        switch (tiempo) {
            case POSTRE:
                return R.color.tiempo_postre;
            case FUERTE:
                return R.color.tiempo_fuerte;
            case PRIMERO:
            default:
                return R.color.tiempo_primero;
        }
    }

    /**
     * Pinta la etiqueta con lo que lleva la orden ("Entradas y bebidas", "Plato fuerte", "Postre"),
     * con el color de su tiempo (fondo bg_badge_pill). Una orden sin tiempo la oculta.
     */
    public static void pintarEtiqueta(TextView etiqueta, Orden orden) {
        String texto = ReglasTiempos.etiquetaDe(orden);
        if (texto == null) {
            etiqueta.setVisibility(View.GONE);
            return;
        }
        etiqueta.setVisibility(View.VISIBLE);
        etiqueta.setText(texto);
        etiqueta.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(etiqueta.getContext(), color(orden.getTiempo()))));
        etiqueta.setTextColor(ContextCompat.getColor(etiqueta.getContext(), R.color.white));
    }

    /** " · Entradas y bebidas" para agregar a un subtítulo (vacío si la orden no tiene tiempo). */
    public static String sufijo(Orden orden) {
        String texto = ReglasTiempos.etiquetaDe(orden);
        return texto == null ? "" : " · " + texto;
    }

    /**
     * Si la línea empieza una categoría distinta a la anterior, agrega al contenedor un encabezado
     * ("ENTRADAS", "BEBIDAS"...). Así cocina y mesero ven el pedido separado por categoría.
     */
    public static void encabezadoSiCambia(LinearLayout contenedor, ItemOrden anterior, ItemOrden actual) {
        String categoria = actual.getCategoriaNombre();
        if (categoria == null || (anterior != null && Objects.equals(anterior.getCategoriaNombre(), categoria))) {
            return;
        }
        Context ctx = contenedor.getContext();
        TextView encabezado = new TextView(ctx);
        encabezado.setText(categoria.toUpperCase(Locale.ROOT));
        encabezado.setTextColor(ContextCompat.getColor(ctx, R.color.texto_secundario));
        encabezado.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        encabezado.setTypeface(Typeface.DEFAULT_BOLD);
        encabezado.setLetterSpacing(0.08f);
        int arriba = Math.round((anterior == null ? 2 : 14) * ctx.getResources().getDisplayMetrics().density);
        encabezado.setPadding(0, arriba, 0, Math.round(4 * ctx.getResources().getDisplayMetrics().density));
        contenedor.addView(encabezado);
    }
}
