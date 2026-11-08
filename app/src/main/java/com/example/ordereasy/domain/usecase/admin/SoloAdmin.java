package com.example.ordereasy.domain.usecase.admin;

import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.domain.usecase.personal.SesionDePersonal;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.ErrorNegocioException;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

/** Ayudas comunes de los casos de uso de administración. */
final class SoloAdmin {

    private SoloAdmin() {
    }

    /** UID del admin con sesión, o null (y avisa al callback con SESION_EXPIRADA). */
    static <T> String uidOAvisar(SesionDePersonal sesion, ResultadoCallback<T> callback) {
        String uid = sesion.uidSiEstaEn(Rol.ADMIN);
        if (uid == null) {
            callback.alCompletar(Resultado.error(ErrorApp.SESION_EXPIRADA));
        }
        return uid;
    }

    /** Ejecuta una validación; si falla, avisa al callback y devuelve false. */
    static <T> boolean validar(Runnable validacion, ResultadoCallback<T> callback) {
        try {
            validacion.run();
            return true;
        } catch (ErrorNegocioException e) {
            callback.alCompletar(Resultado.error(e.getError(), e.getDetalle()));
            return false;
        }
    }
}
