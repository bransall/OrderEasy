package com.example.ordereasy.data.remote;

import com.example.ordereasy.data.model.Usuario;
import com.example.ordereasy.util.Constantes;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.Map;

/** Acceso a la colección usuarios/{uid}. */
public class UsuarioRemote {

    private final CollectionReference coleccion;

    public UsuarioRemote(FirebaseFirestore db) {
        this.coleccion = db.collection(Constantes.COL_USUARIOS);
    }

    public DocumentReference referencia(String uid) {
        return coleccion.document(uid);
    }

    public Task<DocumentSnapshot> obtener(String uid) {
        return referencia(uid).get();
    }

    public Query todos() {
        return coleccion.orderBy("nombre");
    }

    public Task<QuerySnapshot> buscarPorUsuario(String usuario) {
        return coleccion.whereEqualTo("usuario", usuario).limit(1).get();
    }

    public Task<Void> guardar(String uid, Usuario usuario) {
        return referencia(uid).set(usuario);
    }

    public Task<Void> actualizar(String uid, Map<String, Object> campos) {
        return referencia(uid).update(campos);
    }
}
