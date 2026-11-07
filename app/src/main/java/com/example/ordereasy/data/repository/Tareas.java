package com.example.ordereasy.data.repository;

import com.example.ordereasy.data.remote.MapeadorErrores;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;
import com.google.android.gms.tasks.Task;

import java.util.function.Function;

/** Convierte una tarea de Firebase en un {@link Resultado} entregado al callback. */
final class Tareas {

    private Tareas() {
    }

    static <T> void entregar(Task<T> tarea, ResultadoCallback<T> callback) {
        entregar(tarea, dato -> dato, callback);
    }

    /**
     * @param conversion transforma la respuesta de Firebase en el dato que espera la app
     *                   (por ejemplo, un DocumentSnapshot en un Usuario)
     */
    static <A, B> void entregar(Task<A> tarea, Function<A, B> conversion, ResultadoCallback<B> callback) {
        tarea.addOnCompleteListener(t -> {
            if (callback == null) {
                return;
            }
            if (!t.isSuccessful()) {
                callback.alCompletar(MapeadorErrores.aResultado(t.getException()));
                return;
            }
            B dato;
            try {
                dato = conversion.apply(t.getResult());
            } catch (RuntimeException e) {
                callback.alCompletar(MapeadorErrores.aResultado(e));
                return;
            }
            callback.alCompletar(Resultado.exito(dato));
        });
    }
}
