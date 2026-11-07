package com.example.ordereasy.data.repository;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.enums.EstadoOrden;
import com.example.ordereasy.data.enums.EstadoVisita;
import com.example.ordereasy.data.model.ItemOrden;
import com.example.ordereasy.data.model.Mesa;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.data.model.Visita;
import com.example.ordereasy.data.remote.ConsultaLiveData;
import com.example.ordereasy.data.remote.DocumentoLiveData;
import com.example.ordereasy.data.remote.MenuRemote;
import com.example.ordereasy.data.remote.MesaRemote;
import com.example.ordereasy.data.remote.OrdenRemote;
import com.example.ordereasy.data.remote.VisitaRemote;
import com.example.ordereasy.domain.reglas.LineaPedido;
import com.example.ordereasy.domain.reglas.ReglasPedido;
import com.example.ordereasy.util.Constantes;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.ErrorNegocioException;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.AggregateField;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Órdenes: lecturas en tiempo real para cliente, cocina y mesero, e historial y totales para el admin.
 * Crear la orden (fase 3) es una transacción; cambiar su estado se agrega en la fase 4.
 */
public class OrdenRepository {

    public static final int TAMANO_PAGINA_HISTORIAL = 20;

    private final OrdenRemote remote;
    private final VisitaRemote visitaRemote;
    private final MesaRemote mesaRemote;
    private final MenuRemote menuRemote;

    public OrdenRepository(OrdenRemote remote, VisitaRemote visitaRemote, MesaRemote mesaRemote,
                           MenuRemote menuRemote) {
        this.remote = remote;
        this.visitaRemote = visitaRemote;
        this.mesaRemote = mesaRemote;
        this.menuRemote = menuRemote;
    }

    /**
     * Transacción de ConfirmarPedido. En una sola operación:
     * 1. Comprueba que la visita siga ACTIVA, sea de este cliente y siga ocupando su mesa.
     * 2. Relee cada producto: si alguno se agotó o ya no existe, rechaza el pedido indicando cuál.
     * 3. Arma la orden con los precios actuales y recalcula el total (no se usa el de la pantalla).
     * 4. Asigna el siguiente número de orden con el contador.
     * 5. Suma la orden a la visita y marca que la mesa ya tiene pedidos.
     */
    public void crearOrden(String visitaId, String clienteUid, List<LineaPedido> lineas,
                           ResultadoCallback<Orden> callback) {
        DocumentReference visitaRef = visitaRemote.visita(visitaId);
        DocumentReference contadorRef = remote.contador();
        DocumentReference ordenRef = remote.nuevaOrden();

        Task<Orden> tarea = remote.db().runTransaction(t -> {
            DocumentSnapshot visitaDoc = t.get(visitaRef);
            Visita visita = visitaDoc.exists() ? visitaDoc.toObject(Visita.class) : null;
            if (visita == null || visita.getEstado() != EstadoVisita.ACTIVA
                    || !clienteUid.equals(visita.getClienteUid())) {
                throw new ErrorNegocioException(ErrorApp.VISITA_NO_ACTIVA);
            }

            DocumentReference mesaRef = mesaRemote.mesa(visita.getMesaNumero());
            DocumentSnapshot mesaDoc = t.get(mesaRef);
            Mesa mesa = mesaDoc.exists() ? mesaDoc.toObject(Mesa.class) : null;
            if (mesa == null || !visitaId.equals(mesa.getVisitaActivaId())) {
                throw new ErrorNegocioException(ErrorApp.VISITA_NO_ACTIVA);
            }

            DocumentSnapshot contadorDoc = t.get(contadorRef);

            Map<String, Producto> productos = new HashMap<>();
            for (LineaPedido linea : lineas) {
                DocumentSnapshot productoDoc = t.get(menuRemote.producto(linea.getProductoId()));
                productos.put(linea.getProductoId(),
                        productoDoc.exists() ? productoDoc.toObject(Producto.class) : null);
            }

            List<ItemOrden> items = ReglasPedido.construirItems(lineas, productos);

            Long ultimo = contadorDoc.exists() ? contadorDoc.getLong(Constantes.CAMPO_ULTIMO_NUMERO) : null;
            long numero = (ultimo == null ? 0 : ultimo) + 1;

            Orden orden = new Orden();
            orden.setNumero(numero);
            orden.setVisitaId(visitaId);
            orden.setClienteUid(clienteUid);
            orden.setMesaNumero(visita.getMesaNumero());
            orden.setItems(items);
            orden.setTotalCentavos(Orden.calcularTotal(items));
            orden.setEstado(EstadoOrden.RECIBIDA);
            t.set(ordenRef, orden);

            Map<String, Object> contador = new HashMap<>();
            contador.put(Constantes.CAMPO_ULTIMO_NUMERO, numero);
            t.set(contadorRef, contador);

            t.update(visitaRef, "cantidadOrdenes", FieldValue.increment(1));
            if (!mesa.isTienePedidos()) {
                t.update(mesaRef, "tienePedidos", true);
            }

            orden.setId(ordenRef.getId());
            return orden;
        });
        Tareas.entregar(tarea, callback);
    }

    /** IDs de las órdenes de una visita (los necesita TerminarVisita). */
    public void obtenerIdsDeVisita(String visitaId, String clienteUid, ResultadoCallback<List<String>> callback) {
        Tareas.entregar(remote.obtener(remote.deVisita(visitaId, clienteUid)), consulta -> {
            List<String> ids = new ArrayList<>();
            for (DocumentSnapshot doc : consulta.getDocuments()) {
                ids.add(doc.getId());
            }
            return ids;
        }, callback);
    }

    /** Órdenes de la visita del cliente, la más antigua primero (Seguimiento). */
    public LiveData<Resultado<List<Orden>>> escucharDeVisita(String visitaId, String clienteUid) {
        return new ConsultaLiveData<>(remote.deVisita(visitaId, clienteUid), Orden.class,
                Comparadores.ORDEN_POR_CREACION);
    }

    /** RECIBIDAS y COCINANDO, la más antigua primero (Órdenes activas de cocina). */
    public LiveData<Resultado<List<Orden>>> escucharPendientesDeCocina() {
        return new ConsultaLiveData<>(remote.pendientesDeCocina(), Orden.class,
                Comparadores.ORDEN_POR_CREACION);
    }

    /** LISTAS, la que lleva más tiempo esperando primero (Órdenes listas del mesero). */
    public LiveData<Resultado<List<Orden>>> escucharListasParaEntregar() {
        return new ConsultaLiveData<>(remote.listasParaEntregar(), Orden.class,
                Comparadores.ORDEN_POR_HORA_LISTA);
    }

    /** Una orden en tiempo real (Detalle de orden y Detalle de entrega). */
    public LiveData<Resultado<Orden>> escuchar(String ordenId) {
        return new DocumentoLiveData<>(remote.orden(ordenId), Orden.class);
    }

    /**
     * Historial desde una fecha, por páginas.
     *
     * @param anterior la página anterior, o null para pedir la primera
     */
    public void obtenerHistorial(Date desde, PaginaOrdenes anterior, ResultadoCallback<PaginaOrdenes> callback) {
        DocumentSnapshot despuesDe = anterior == null ? null : anterior.getUltimo();
        Tareas.entregar(remote.obtener(remote.historial(desde, TAMANO_PAGINA_HISTORIAL, despuesDe)),
                OrdenRepository::aPagina, callback);
    }

    /** Cantidad de órdenes creadas desde una fecha ("Órdenes hoy"). */
    public void contarCreadasDesde(Date desde, ResultadoCallback<Long> callback) {
        Tareas.entregar(remote.contarCreadasDesde(desde), snapshot -> snapshot.getCount(), callback);
    }

    /** Suma en centavos de las órdenes entregadas desde una fecha ("Ingresos hoy"). */
    public void sumarIngresosDesde(Date desde, ResultadoCallback<Long> callback) {
        AggregateField suma = AggregateField.sum(OrdenRemote.CAMPO_TOTAL);
        Tareas.entregar(remote.sumarEntregadasDesde(desde), snapshot -> {
            Object valor = snapshot.get(suma);
            return valor instanceof Number ? ((Number) valor).longValue() : 0L;
        }, callback);
    }

    private static PaginaOrdenes aPagina(QuerySnapshot consulta) {
        List<DocumentSnapshot> docs = consulta.getDocuments();
        DocumentSnapshot ultimo = docs.isEmpty() ? null : docs.get(docs.size() - 1);
        boolean hayMas = docs.size() == TAMANO_PAGINA_HISTORIAL;
        return new PaginaOrdenes(consulta.toObjects(Orden.class), ultimo, hayMas);
    }
}
