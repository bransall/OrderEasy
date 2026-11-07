package com.example.ordereasy;

import android.app.Application;

/**
 * Punto de entrada de la aplicación.
 *
 * Firebase se inicializa solo gracias al plugin google-services (lee app/google-services.json).
 * El contenedor de dependencias se crea la primera vez que se pide, no al abrir la app.
 */
public class OrderEasyApp extends Application {

    private static OrderEasyApp instancia;
    private ContenedorDependencias contenedor;

    @Override
    public void onCreate() {
        super.onCreate();
        instancia = this;
    }

    public static OrderEasyApp getInstancia() {
        return instancia;
    }

    public synchronized ContenedorDependencias getContenedor() {
        if (contenedor == null) {
            contenedor = new ContenedorDependencias(this);
        }
        return contenedor;
    }
}
