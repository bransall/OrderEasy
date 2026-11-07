package com.example.ordereasy.data.remote;

import com.example.ordereasy.util.Constantes;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

/** Acceso a mesas/{numero} y a codigosMesa/{numero}. */
public class MesaRemote {

    private final FirebaseFirestore db;
    private final CollectionReference mesas;
    private final CollectionReference codigos;

    public MesaRemote(FirebaseFirestore db) {
        this.db = db;
        this.mesas = db.collection(Constantes.COL_MESAS);
        this.codigos = db.collection(Constantes.COL_CODIGOS_MESA);
    }

    public FirebaseFirestore db() {
        return db;
    }

    public DocumentReference mesa(int numero) {
        return mesas.document(String.valueOf(numero));
    }

    public DocumentReference codigo(int numero) {
        return codigos.document(String.valueOf(numero));
    }

    public Task<DocumentSnapshot> obtener(int numero) {
        return mesa(numero).get();
    }

    public Task<DocumentSnapshot> obtenerCodigo(int numero) {
        return codigo(numero).get();
    }

    public Query todas() {
        return mesas.orderBy("numero");
    }
}
