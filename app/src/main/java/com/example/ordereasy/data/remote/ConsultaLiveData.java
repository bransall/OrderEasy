package com.example.ordereasy.data.remote;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.util.Resultado;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Escucha una consulta de Firestore en tiempo real y la entrega como LiveData.
 * El listener se activa solo mientras haya una pantalla observando y se quita al salir de ella,
 * así no quedan conexiones abiertas ni fugas de memoria.
 */
public class ConsultaLiveData<T> extends LiveData<Resultado<List<T>>> {

    private final Query consulta;
    private final Class<T> tipo;
    private final Comparator<T> orden;
    private ListenerRegistration registro;

    public ConsultaLiveData(Query consulta, Class<T> tipo) {
        this(consulta, tipo, null);
    }

    /**
     * @param orden orden que se aplica en el teléfono (evita crear índices compuestos en Firestore);
     *              null para dejar el orden de la consulta
     */
    public ConsultaLiveData(Query consulta, Class<T> tipo, Comparator<T> orden) {
        this.consulta = consulta;
        this.tipo = tipo;
        this.orden = orden;
    }

    @Override
    protected void onActive() {
        registro = consulta.addSnapshotListener((snapshot, error) -> {
            if (error != null) {
                setValue(MapeadorErrores.aResultado(error));
                return;
            }
            if (snapshot == null) {
                return;
            }
            List<T> lista = new ArrayList<>(snapshot.toObjects(tipo));
            if (orden != null) {
                Collections.sort(lista, orden);
            }
            setValue(Resultado.exito(lista));
        });
    }

    @Override
    protected void onInactive() {
        if (registro != null) {
            registro.remove();
            registro = null;
        }
    }
}
