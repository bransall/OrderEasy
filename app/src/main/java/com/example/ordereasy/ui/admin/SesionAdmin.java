package com.example.ordereasy.ui.admin;

import android.app.Activity;

import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.ui.comun.Modulos;

/** Revisión común de las pantallas del admin: si la sesión ya no existe, vuelve al inicio. */
final class SesionAdmin {

    private SesionAdmin() {
    }

    /** @return true si la pantalla puede seguir; false si ya se mandó al inicio (y se cerró). */
    static boolean vigente(Activity pantalla) {
        if (OrderEasyApp.getInstancia().getContenedor().getRestaurarSesion().haySesionGuardada()) {
            return true;
        }
        Modulos.irAlInicio(pantalla);
        pantalla.finish();
        return false;
    }
}
