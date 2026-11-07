package com.example.ordereasy.util;

/** Recibe el resultado de una operación asíncrona (Firebase responde en segundo plano). */
public interface ResultadoCallback<T> {
    void alCompletar(Resultado<T> resultado);
}
