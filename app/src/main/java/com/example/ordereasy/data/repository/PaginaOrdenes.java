package com.example.ordereasy.data.repository;

import com.example.ordereasy.data.model.Orden;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.List;

/** Una página del historial. Para pedir la siguiente se devuelve esta misma página al repositorio. */
public class PaginaOrdenes {

    private final List<Orden> ordenes;
    private final DocumentSnapshot ultimo;
    private final boolean hayMas;

    PaginaOrdenes(List<Orden> ordenes, DocumentSnapshot ultimo, boolean hayMas) {
        this.ordenes = ordenes;
        this.ultimo = ultimo;
        this.hayMas = hayMas;
    }

    public List<Orden> getOrdenes() {
        return ordenes;
    }

    public boolean hayMas() {
        return hayMas;
    }

    DocumentSnapshot getUltimo() {
        return ultimo;
    }
}
