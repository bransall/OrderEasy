package com.example.ordereasy.data.remote;

import com.example.ordereasy.data.enums.EstadoOrden;
import com.example.ordereasy.util.Constantes;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.AggregateField;
import com.google.firebase.firestore.AggregateQuerySnapshot;
import com.google.firebase.firestore.AggregateSource;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.Arrays;
import java.util.Date;

/**
 * Acceso a ordenes/{id} y al contador contadores/ordenes.
 * Las consultas evitan índices compuestos: cuando hay pocos resultados (órdenes de una visita,
 * pendientes de cocina, listas para entregar) el orden se aplica en el teléfono.
 */
public class OrdenRemote {

    public static final String CAMPO_TOTAL = "totalCentavos";

    private final FirebaseFirestore db;
    private final CollectionReference ordenes;

    public OrdenRemote(FirebaseFirestore db) {
        this.db = db;
        this.ordenes = db.collection(Constantes.COL_ORDENES);
    }

    public FirebaseFirestore db() {
        return db;
    }

    public DocumentReference orden(String id) {
        return ordenes.document(id);
    }

    public DocumentReference nuevaOrden() {
        return ordenes.document();
    }

    public DocumentReference contador() {
        return db.collection(Constantes.COL_CONTADORES).document(Constantes.DOC_CONTADOR_ORDENES);
    }

    /**
     * Órdenes de una visita. El filtro por clienteUid es obligatorio: las reglas de seguridad
     * solo permiten al cliente consultar sus propias órdenes.
     */
    public Query deVisita(String visitaId, String clienteUid) {
        return ordenes.whereEqualTo("visitaId", visitaId)
                .whereEqualTo("clienteUid", clienteUid);
    }

    /** Órdenes de una visita sin filtrar por cliente (solo el admin tiene permiso para esta consulta). */
    public Query deVisitaComoAdmin(String visitaId) {
        return ordenes.whereEqualTo("visitaId", visitaId);
    }

    /** Órdenes RECIBIDAS y COCINANDO (pantalla de cocina). */
    public Query pendientesDeCocina() {
        return ordenes.whereIn("estado",
                Arrays.asList(EstadoOrden.RECIBIDA.name(), EstadoOrden.COCINANDO.name()));
    }

    /** Órdenes LISTAS (pantalla del mesero). */
    public Query listasParaEntregar() {
        return ordenes.whereEqualTo("estado", EstadoOrden.LISTA.name());
    }

    /** Órdenes que todavía no terminan (para validar que se pueda borrar un producto). */
    public Query enCurso() {
        return ordenes.whereIn("estado", Arrays.asList(
                EstadoOrden.RECIBIDA.name(), EstadoOrden.COCINANDO.name(), EstadoOrden.LISTA.name()));
    }

    /** Historial desde una fecha, de la más reciente a la más antigua, por páginas. */
    public Query historial(Date desde, int tamanoPagina, DocumentSnapshot despuesDe) {
        Query q = ordenes.whereGreaterThanOrEqualTo("horaCreacion", new Timestamp(desde))
                .orderBy("horaCreacion", Query.Direction.DESCENDING)
                .limit(tamanoPagina);
        return despuesDe == null ? q : q.startAfter(despuesDe);
    }

    /** Órdenes creadas desde una fecha (panel del admin en tiempo real; un solo filtro, sin índice compuesto). */
    public Query creadasDesde(Date desde) {
        return ordenes.whereGreaterThanOrEqualTo("horaCreacion", new Timestamp(desde));
    }

    public Task<QuerySnapshot> obtener(Query consulta) {
        return consulta.get();
    }

    /** Cantidad de órdenes creadas desde una fecha (se cuentan en el servidor, sin descargarlas). */
    public Task<AggregateQuerySnapshot> contarCreadasDesde(Date desde) {
        return ordenes.whereGreaterThanOrEqualTo("horaCreacion", new Timestamp(desde))
                .count()
                .get(AggregateSource.SERVER);
    }

    /**
     * Suma de los totales de las órdenes entregadas desde una fecha.
     * Solo las órdenes ENTREGADAS tienen horaEntrega, así que el filtro ya excluye las demás.
     */
    public Task<AggregateQuerySnapshot> sumarEntregadasDesde(Date desde) {
        return ordenes.whereGreaterThanOrEqualTo("horaEntrega", new Timestamp(desde))
                .aggregate(AggregateField.sum(CAMPO_TOTAL))
                .get(AggregateSource.SERVER);
    }
}
