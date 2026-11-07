package com.example.ordereasy.data.repository;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.enums.EstadoMesa;
import com.example.ordereasy.data.enums.EstadoOrden;
import com.example.ordereasy.data.enums.EstadoVisita;
import com.example.ordereasy.data.model.Mesa;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.model.Visita;
import com.example.ordereasy.data.remote.DocumentoLiveData;
import com.example.ordereasy.data.remote.MesaRemote;
import com.example.ordereasy.data.remote.OrdenRemote;
import com.example.ordereasy.data.remote.VisitaRemote;
import com.example.ordereasy.domain.reglas.DisponibilidadMesa;
import com.example.ordereasy.domain.reglas.ReglasMesa;
import com.example.ordereasy.domain.reglas.ReglasVisita;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.ErrorNegocioException;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Visitas de los clientes: lectura, registro de llegada y fin de la visita. */
public class VisitaRepository {

    private final VisitaRemote remote;
    private final MesaRemote mesaRemote;
    private final OrdenRemote ordenRemote;

    public VisitaRepository(VisitaRemote remote, MesaRemote mesaRemote, OrdenRemote ordenRemote) {
        this.remote = remote;
        this.mesaRemote = mesaRemote;
        this.ordenRemote = ordenRemote;
    }

    public void obtener(String visitaId, ResultadoCallback<Visita> callback) {
        Tareas.entregar(remote.obtener(visitaId),
                doc -> doc.exists() ? doc.toObject(Visita.class) : null, callback);
    }

    /**
     * La visita en tiempo real. Si el admin libera la mesa, el teléfono del cliente se entera al
     * momento y puede volver al inicio.
     */
    public LiveData<Resultado<Visita>> escuchar(String visitaId) {
        return new DocumentoLiveData<>(remote.visita(visitaId), Visita.class);
    }

    /**
     * Transacción de RegistrarLlegada. En una sola operación:
     * 1. Lee la mesa y comprueba que exista y que esté libre o abandonada.
     * 2. Crea la visita con el código que envió el cliente.
     * 3. Marca la mesa como OCUPADA por esta visita.
     * 4. Si la mesa estaba abandonada, cancela la visita anterior.
     * Las reglas de Firestore rechazan la escritura si el código no coincide con codigosMesa/{numero}.
     */
    public void registrarLlegada(int numeroMesa, String codigo, String clienteUid, long ahoraMillis,
                                 ResultadoCallback<Visita> callback) {
        DocumentReference mesaRef = mesaRemote.mesa(numeroMesa);
        DocumentReference visitaRef = remote.nuevaVisita();

        Task<Visita> tarea = remote.db().runTransaction(t -> {
            DocumentSnapshot mesaDoc = t.get(mesaRef);
            Mesa mesa = mesaDoc.exists() ? mesaDoc.toObject(Mesa.class) : null;

            DisponibilidadMesa disponibilidad = ReglasMesa.evaluar(mesa, ahoraMillis);
            if (disponibilidad == DisponibilidadMesa.NO_EXISTE) {
                throw new ErrorNegocioException(ErrorApp.MESA_INEXISTENTE);
            }
            if (disponibilidad == DisponibilidadMesa.OCUPADA) {
                throw new ErrorNegocioException(ErrorApp.MESA_OCUPADA);
            }

            Visita visita = new Visita();
            visita.setMesaId(mesaRef.getId());
            visita.setMesaNumero(numeroMesa);
            visita.setClienteUid(clienteUid);
            visita.setCodigoUsado(codigo);
            visita.setEstado(EstadoVisita.ACTIVA);
            visita.setCantidadOrdenes(0);
            t.set(visitaRef, visita);

            Map<String, Object> mesaOcupada = new HashMap<>();
            mesaOcupada.put("estado", EstadoMesa.OCUPADA.name());
            mesaOcupada.put("visitaActivaId", visitaRef.getId());
            mesaOcupada.put("ocupadaDesde", FieldValue.serverTimestamp());
            mesaOcupada.put("tienePedidos", false);
            t.update(mesaRef, mesaOcupada);

            if (disponibilidad == DisponibilidadMesa.ABANDONADA && mesa.getVisitaActivaId() != null) {
                Map<String, Object> cancelada = new HashMap<>();
                cancelada.put("estado", EstadoVisita.CANCELADA.name());
                cancelada.put("horaSalida", FieldValue.serverTimestamp());
                t.update(remote.visita(mesa.getVisitaActivaId()), cancelada);
            }

            visita.setId(visitaRef.getId());
            return visita;
        });
        Tareas.entregar(tarea, callback);
    }

    /**
     * Transacción de TerminarVisita. En una sola operación:
     * 1. Relee la visita y cada una de sus órdenes.
     * 2. Aplica {@link ReglasVisita#estadoAlTerminar}: si alguna orden está COCINANDO o LISTA, no termina.
     * 3. Cancela las órdenes RECIBIDAS, cierra la visita y libera la mesa.
     *
     * @param ordenIds IDs de las órdenes de la visita (Firestore no permite consultas dentro de una
     *                 transacción; si llegó un pedido nuevo mientras tanto, se pide reintentar)
     * @return el estado final de la visita (CERRADA o CANCELADA). Si ya estaba terminada, su estado.
     */
    public void terminar(String visitaId, String clienteUid, List<String> ordenIds,
                         ResultadoCallback<EstadoVisita> callback) {
        DocumentReference visitaRef = remote.visita(visitaId);

        Task<EstadoVisita> tarea = remote.db().runTransaction(t -> {
            DocumentSnapshot visitaDoc = t.get(visitaRef);
            if (!visitaDoc.exists()) {
                throw new ErrorNegocioException(ErrorApp.VISITA_NO_ACTIVA);
            }
            Visita visita = visitaDoc.toObject(Visita.class);
            if (!clienteUid.equals(visita.getClienteUid())) {
                throw new ErrorNegocioException(ErrorApp.SIN_PERMISO);
            }
            if (visita.getEstado() != EstadoVisita.ACTIVA) {
                return visita.getEstado();
            }
            if (visita.getCantidadOrdenes() != ordenIds.size()) {
                throw new ErrorNegocioException(ErrorApp.DATOS_DESACTUALIZADOS);
            }

            DocumentReference mesaRef = mesaRemote.mesa(visita.getMesaNumero());
            DocumentSnapshot mesaDoc = t.get(mesaRef);

            List<EstadoOrden> estados = new ArrayList<>();
            List<DocumentReference> recibidas = new ArrayList<>();
            for (String ordenId : ordenIds) {
                DocumentReference ordenRef = ordenRemote.orden(ordenId);
                DocumentSnapshot ordenDoc = t.get(ordenRef);
                Orden orden = ordenDoc.exists() ? ordenDoc.toObject(Orden.class) : null;
                if (orden == null || orden.getEstado() == null) {
                    throw new ErrorNegocioException(ErrorApp.DATOS_DESACTUALIZADOS);
                }
                estados.add(orden.getEstado());
                if (orden.getEstado() == EstadoOrden.RECIBIDA) {
                    recibidas.add(ordenRef);
                }
            }

            EstadoVisita estadoFinal = ReglasVisita.estadoAlTerminar(estados);

            for (DocumentReference ordenRef : recibidas) {
                t.update(ordenRef, "estado", EstadoOrden.CANCELADA.name());
            }

            Map<String, Object> visitaTerminada = new HashMap<>();
            visitaTerminada.put("estado", estadoFinal.name());
            visitaTerminada.put("horaSalida", FieldValue.serverTimestamp());
            t.update(visitaRef, visitaTerminada);

            Mesa mesa = mesaDoc.exists() ? mesaDoc.toObject(Mesa.class) : null;
            if (mesa != null && visitaId.equals(mesa.getVisitaActivaId())) {
                t.update(mesaRef, mesaLibre());
            }
            return estadoFinal;
        });
        Tareas.entregar(tarea, callback);
    }

    /** Campos de una mesa liberada. También lo usará el admin al liberar una mesa manualmente. */
    static Map<String, Object> mesaLibre() {
        Map<String, Object> libre = new HashMap<>();
        libre.put("estado", EstadoMesa.LIBRE.name());
        libre.put("visitaActivaId", null);
        libre.put("ocupadaDesde", null);
        libre.put("tienePedidos", false);
        return libre;
    }
}
