package com.example.ordereasy.data.remote;

import com.example.ordereasy.util.Constantes;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

/** Acceso a visitas/{id}. */
public class VisitaRemote {

    private final FirebaseFirestore db;
    private final CollectionReference visitas;

    public VisitaRemote(FirebaseFirestore db) {
        this.db = db;
        this.visitas = db.collection(Constantes.COL_VISITAS);
    }

    public FirebaseFirestore db() {
        return db;
    }

    public DocumentReference visita(String id) {
        return visitas.document(id);
    }

    /** Referencia con un ID nuevo, para crear la visita dentro de una transacción. */
    public DocumentReference nuevaVisita() {
        return visitas.document();
    }

    public Task<DocumentSnapshot> obtener(String id) {
        return visita(id).get();
    }
}
