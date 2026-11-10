package com.example.ordereasy.data.remote;

import android.util.Log;

import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.ErrorNegocioException;
import com.example.ordereasy.util.Resultado;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.firestore.FirebaseFirestoreException;

/** Convierte las excepciones de Firebase en errores que la interfaz sabe mostrar. */
public final class MapeadorErrores {

    /** Filtro para Logcat en Android Studio. */
    private static final String ETIQUETA = "OrderEasy";

    private MapeadorErrores() {
    }

    public static <T> Resultado<T> aResultado(Throwable excepcion) {
        // Registro técnico para depurar: el usuario ve el mensaje amigable, Logcat el error real.
        Log.w(ETIQUETA, "Error de Firebase: " + excepcion, excepcion);
        // Las reglas de negocio lanzadas dentro de una transacción pueden venir envueltas.
        for (Throwable t = excepcion; t != null; t = t.getCause()) {
            if (t instanceof ErrorNegocioException) {
                ErrorNegocioException e = (ErrorNegocioException) t;
                return Resultado.error(e.getError(), e.getDetalle());
            }
        }
        return Resultado.error(aError(excepcion));
    }

    public static ErrorApp aError(Throwable excepcion) {
        for (Throwable t = excepcion; t != null; t = t.getCause()) {
            if (t instanceof FirebaseNetworkException) {
                return ErrorApp.SIN_CONEXION;
            }
            if (t instanceof FirebaseAuthUserCollisionException) {
                return ErrorApp.USUARIO_DUPLICADO;
            }
            if (t instanceof FirebaseAuthInvalidUserException
                    || t instanceof FirebaseAuthInvalidCredentialsException) {
                return ErrorApp.CREDENCIALES_INVALIDAS;
            }
            if (t instanceof FirebaseFirestoreException) {
                switch (((FirebaseFirestoreException) t).getCode()) {
                    case UNAVAILABLE:
                    case DEADLINE_EXCEEDED:
                        return ErrorApp.SIN_CONEXION;
                    case PERMISSION_DENIED:
                    case UNAUTHENTICATED:
                        return ErrorApp.SIN_PERMISO;
                    default:
                        return ErrorApp.DESCONOCIDO;
                }
            }
        }
        return ErrorApp.DESCONOCIDO;
    }
}
