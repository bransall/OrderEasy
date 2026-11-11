package com.example.ordereasy.session;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Copia en el teléfono del nombre del restaurante, para mostrarlo al instante al abrir una
 * pantalla (aunque el internet esté lento). Se actualiza cada vez que llega el dato de Firestore.
 */
public class PreferenciasRestaurante {

    private static final String ARCHIVO = "restaurante";
    private static final String CLAVE_NOMBRE = "nombre";

    private final SharedPreferences prefs;

    public PreferenciasRestaurante(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE);
    }

    /** El último nombre conocido, o null si nunca se configuró. */
    public String getNombre() {
        return prefs.getString(CLAVE_NOMBRE, null);
    }

    public void guardarNombre(String nombre) {
        if (nombre == null) {
            prefs.edit().remove(CLAVE_NOMBRE).apply();
        } else {
            prefs.edit().putString(CLAVE_NOMBRE, nombre).apply();
        }
    }
}
