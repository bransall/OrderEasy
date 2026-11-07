package com.example.ordereasy.session;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.ordereasy.data.enums.Rol;

/**
 * Datos del empleado con sesión abierta: con qué rol entró y su nombre ("Hola, Administrador").
 * La sesión real la mantiene Firebase Auth; esto solo evita volver a leer el usuario en cada pantalla.
 */
public class SesionPersonal {

    private static final String ARCHIVO = "sesion_personal";
    private static final String CLAVE_UID = "uid";
    private static final String CLAVE_NOMBRE = "nombre";
    private static final String CLAVE_ROL = "rol";

    private final SharedPreferences prefs;

    public SesionPersonal(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE);
    }

    public void guardar(String uid, String nombre, Rol rol) {
        prefs.edit()
                .putString(CLAVE_UID, uid)
                .putString(CLAVE_NOMBRE, nombre)
                .putString(CLAVE_ROL, rol.name())
                .apply();
    }

    public boolean haySesion() {
        return getUid() != null && getRol() != null;
    }

    public String getUid() {
        return prefs.getString(CLAVE_UID, null);
    }

    public String getNombre() {
        return prefs.getString(CLAVE_NOMBRE, null);
    }

    /** Rol con el que entró, o null si no hay sesión o el valor guardado no es válido. */
    public Rol getRol() {
        String valor = prefs.getString(CLAVE_ROL, null);
        if (valor == null) {
            return null;
        }
        try {
            return Rol.valueOf(valor);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public void limpiar() {
        prefs.edit().clear().apply();
    }
}
