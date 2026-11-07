package com.example.ordereasy.util;

/**
 * Se lanza dentro de una transacción de Firestore cuando falla una regla de negocio
 * (mesa ocupada, producto agotado...). La transacción se cancela sin escribir nada y el
 * error llega a la interfaz convertido en {@link Resultado#error(ErrorApp, String)}.
 */
public class ErrorNegocioException extends RuntimeException {

    private final ErrorApp error;
    private final String detalle;

    public ErrorNegocioException(ErrorApp error) {
        this(error, null);
    }

    public ErrorNegocioException(ErrorApp error, String detalle) {
        super(error.name() + (detalle == null ? "" : ": " + detalle));
        this.error = error;
        this.detalle = detalle;
    }

    public ErrorApp getError() {
        return error;
    }

    public String getDetalle() {
        return detalle;
    }
}
