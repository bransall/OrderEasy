package com.example.ordereasy.data.remote;

import com.example.ordereasy.util.Constantes;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

/** Acceso a configuracion/restaurante. */
public class ConfiguracionRemote {

    private final FirebaseFirestore db;

    public ConfiguracionRemote(FirebaseFirestore db) {
        this.db = db;
    }

    public DocumentReference restaurante() {
        return db.collection(Constantes.COL_CONFIGURACION).document(Constantes.DOC_RESTAURANTE);
    }
}
