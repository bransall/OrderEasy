package com.example.ordereasy.data.repository;

import com.example.ordereasy.data.model.Orden;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.Date;
import java.util.List;

/**
 * Una página del historial. Para pedir la siguiente se devuelve esta misma página al repositorio;
 * así todas las páginas usan la misma fecha de inicio aunque se cargue pasada la medianoche.
 */
public class PaginaOrdenes {

    private final List<Orden> ordenes;
    private final DocumentSnapshot ultimo;
    private final boolean hayMas;
    private final Date desde;

    PaginaOrdenes(List<Orden> ordenes, DocumentSnapshot ultimo, boolean hayMas, Date desde) {
        this.ordenes = ordenes;
        this.ultimo = ultimo;
        this.hayMas = hayMas;
        this.desde = desde;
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

    Date getDesde() {
        return desde;
    }
}
