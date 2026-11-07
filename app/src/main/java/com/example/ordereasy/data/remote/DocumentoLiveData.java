package com.example.ordereasy.data.remote;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.util.Resultado;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.ListenerRegistration;

/**
 * Escucha un documento de Firestore en tiempo real y lo entrega como LiveData.
 * Si el documento no existe, entrega éxito con dato null.
 */
public class DocumentoLiveData<T> extends LiveData<Resultado<T>> {

    private final DocumentReference referencia;
    private final Class<T> tipo;
    private ListenerRegistration registro;

    public DocumentoLiveData(DocumentReference referencia, Class<T> tipo) {
        this.referencia = referencia;
        this.tipo = tipo;
    }

    @Override
    protected void onActive() {
        registro = referencia.addSnapshotListener((snapshot, error) -> {
            if (error != null) {
                setValue(MapeadorErrores.aResultado(error));
                return;
            }
            if (snapshot == null || !snapshot.exists()) {
                setValue(Resultado.exito(null));
                return;
            }
            setValue(Resultado.exito(snapshot.toObject(tipo)));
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
