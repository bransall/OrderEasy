package com.example.ordereasy.ui.comun;

/**
 * Valor que se entrega una sola vez a través de LiveData (navegar, mostrar un mensaje).
 * Evita que, al girar la pantalla, se repita la navegación o el mensaje.
 */
public class Evento<T> {

    private final T contenido;
    private boolean usado;

    public Evento(T contenido) {
        this.contenido = contenido;
    }

    /** Si ya se entregó (útil cuando el contenido puede ser null a propósito). */
    public boolean yaSeTomo() {
        return usado;
    }

    /** Devuelve el contenido la primera vez; después, null. */
    public T tomar() {
        if (usado) {
            return null;
        }
        usado = true;
        return contenido;
    }
}
