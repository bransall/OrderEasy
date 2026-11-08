package com.example.ordereasy.util;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Hilos de trabajo de la app.
 * - disco: operaciones con Room (Android no permite usar la base local en el hilo principal).
 * - red: subidas a Cloudinary (las conexiones HTTP tampoco pueden ir en el hilo principal).
 * - principal: para devolver resultados a la interfaz.
 */
public final class Ejecutores {

    private static final Executor DISCO = Executors.newSingleThreadExecutor();
    private static final Executor RED = Executors.newCachedThreadPool();
    private static Executor principal;

    private Ejecutores() {
    }

    public static Executor disco() {
        return DISCO;
    }

    public static Executor red() {
        return RED;
    }

    public static synchronized Executor principal() {
        if (principal == null) {
            Handler handler = new Handler(Looper.getMainLooper());
            principal = handler::post;
        }
        return principal;
    }
}
