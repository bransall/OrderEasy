package com.example.ordereasy.data.remote;

import com.example.ordereasy.util.Constantes;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

/** Acceso a categorias/{id} y productos/{id}. */
public class MenuRemote {

    private final FirebaseFirestore db;
    private final CollectionReference categorias;
    private final CollectionReference productos;

    public MenuRemote(FirebaseFirestore db) {
        this.db = db;
        this.categorias = db.collection(Constantes.COL_CATEGORIAS);
        this.productos = db.collection(Constantes.COL_PRODUCTOS);
    }

    public FirebaseFirestore db() {
        return db;
    }

    public Query categorias() {
        return categorias.orderBy("orden");
    }

    public DocumentReference categoria(String id) {
        return categorias.document(id);
    }

    public DocumentReference nuevaCategoria() {
        return categorias.document();
    }

    /** Productos de una categoría. Se ordenan por nombre en el teléfono para no necesitar un índice compuesto. */
    public Query productosDeCategoria(String categoriaId) {
        return productos.whereEqualTo("categoriaId", categoriaId);
    }

    public Query todosLosProductos() {
        return productos.orderBy("nombre");
    }

    public DocumentReference producto(String id) {
        return productos.document(id);
    }

    public DocumentReference nuevoProducto() {
        return productos.document();
    }

    public Task<DocumentSnapshot> obtenerProducto(String id) {
        return producto(id).get();
    }
}
