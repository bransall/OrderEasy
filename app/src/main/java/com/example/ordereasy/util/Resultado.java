package com.example.ordereasy.util;

/**
 * Respuesta de una operación del backend: o trae un dato (éxito) o un {@link ErrorApp}.
 * Así la interfaz nunca recibe excepciones de Firebase, solo errores que sabe mostrar.
 *
 * @param <T> tipo del dato en caso de éxito
 */
public final class Resultado<T> {

    private final T dato;
    private final ErrorApp error;
    /** Información adicional, por ejemplo el nombre del producto agotado. */
    private final String detalle;

    private Resultado(T dato, ErrorApp error, String detalle) {
        this.dato = dato;
        this.error = error;
        this.detalle = detalle;
    }

    public static <T> Resultado<T> exito(T dato) {
        return new Resultado<>(dato, null, null);
    }

    public static <T> Resultado<T> error(ErrorApp error) {
        return new Resultado<>(null, error, null);
    }

    public static <T> Resultado<T> error(ErrorApp error, String detalle) {
        return new Resultado<>(null, error, detalle);
    }

    public boolean esExito() {
        return error == null;
    }

    public T getDato() {
        return dato;
    }

    public ErrorApp getError() {
        return error;
    }

    public String getDetalle() {
        return detalle;
    }

    /** Mensaje para mostrar al usuario, o null si fue éxito. */
    public String getMensaje() {
        if (error == null) {
            return null;
        }
        if (detalle == null || detalle.isEmpty()) {
            return error.getMensaje();
        }
        return error.getMensaje() + ": " + detalle;
    }
}
