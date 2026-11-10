package com.example.ordereasy.ui.comun;

import android.app.Activity;
import android.content.Intent;

import androidx.annotation.ColorRes;

import com.example.ordereasy.R;
import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.ui.admin.PanelAdminActivity;
import com.example.ordereasy.ui.cocina.OrdenesCocinaActivity;
import com.example.ordereasy.ui.inicio.InicioActivity;
import com.example.ordereasy.ui.mesero.OrdenesListasActivity;

/** Color de cada módulo y navegación entre módulos. */
public final class Modulos {

    private Modulos() {
    }

    @ColorRes
    public static int color(Rol modulo) {
        if (modulo == null) {
            return R.color.modulo_cliente;
        }
        switch (modulo) {
            case COCINA:
                return R.color.modulo_cocina;
            case MESERO:
                return R.color.modulo_mesero;
            default:
                return R.color.modulo_admin;
        }
    }

    /**
     * Abre la pantalla principal del módulo y cierra las anteriores, para que "atrás" no regrese
     * al login.
     */
    public static void abrir(Activity desde, Rol modulo) {
        Class<?> destino;
        switch (modulo) {
            case ADMIN:
                destino = PanelAdminActivity.class;
                break;
            case COCINA:
                destino = OrdenesCocinaActivity.class;
                break;
            case MESERO:
            default:
                destino = OrdenesListasActivity.class;
                break;
        }
        Intent intent = new Intent(desde, destino);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        desde.startActivity(intent);
    }

    /** Vuelve a la pantalla de inicio cerrando todo lo demás (al salir o si la sesión expiró). */
    public static void irAlInicio(Activity desde) {
        Intent intent = new Intent(desde, InicioActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        desde.startActivity(intent);
    }
}
