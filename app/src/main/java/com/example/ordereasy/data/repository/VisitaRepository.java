package com.example.ordereasy.data.repository;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.enums.EstadoMesa;
import com.example.ordereasy.data.enums.EstadoOrden;
import com.example.ordereasy.data.enums.EstadoVisita;
import com.example.ordereasy.data.enums.FormaPago;
import com.example.ordereasy.data.model.Mesa;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.model.Visita;
import com.example.ordereasy.data.remote.ConsultaLiveData;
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
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Transaction;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Visitas de los clientes: lectura, registro de llegada, cuenta, cobro y fin de la visita. */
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
            // Se escriben solo los campos de una visita nueva (no el objeto completo): los de la cuenta
            // (consumo, forma de pago...) se agregan después. Así las reglas aceptan el documento
            // aunque todavía no se hayan publicado las de cuenta y cobro.
            Map<String, Object> nueva = new HashMap<>();
            nueva.put("mesaId", visita.getMesaId());
            nueva.put("mesaNumero", numeroMesa);
            nueva.put("clienteUid", clienteUid);
            nueva.put("codigoUsado", codigo);
            nueva.put("horaEntrada", FieldValue.serverTimestamp());
            nueva.put("horaSalida", null);
            nueva.put("estado", EstadoVisita.ACTIVA.name());
            nueva.put("cantidadOrdenes", 0);
            t.set(visitaRef, nueva);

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
     * Transacción para terminar una visita SIN consumo: la usan el cliente ("Terminar visita") y el
     * admin ("Liberar mesa"). Si ya se entregó algo, hay que pedir la cuenta y cobrar. En una sola operación:
     * 1. Relee la visita, su mesa y cada una de sus órdenes.
     * 2. Aplica {@link ReglasVisita#estadoAlTerminar}: si algo se cocina, está listo o ya se entregó, no termina.
     * 3. Cancela las órdenes RECIBIDAS, cierra la visita (CANCELADA) y libera la mesa.
     *
     * @param clienteUid uid del cliente dueño de la visita, o null si lo hace el admin
     * @param ordenIds   IDs de las órdenes de la visita (Firestore no permite consultas dentro de una
     *                   transacción; si llegó un pedido nuevo mientras tanto, se pide reintentar)
     * @return el estado final de la visita (CANCELADA). Si ya estaba terminada, su estado
     *         (y si la mesa seguía apuntando a ella, la libera).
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
            if (clienteUid != null && !clienteUid.equals(visita.getClienteUid())) {
                throw new ErrorNegocioException(ErrorApp.SIN_PERMISO);
            }

            DocumentReference mesaRef = mesaRemote.mesa(visita.getMesaNumero());
            DocumentSnapshot mesaDoc = t.get(mesaRef);
            Mesa mesa = mesaDoc.exists() ? mesaDoc.toObject(Mesa.class) : null;
            boolean mesaEsDeEstaVisita = mesa != null && visitaId.equals(mesa.getVisitaActivaId());

            if (visita.getEstado().esFinal()) {
                if (mesaEsDeEstaVisita) {
                    t.update(mesaRef, mesaLibre());
                }
                return visita.getEstado();
            }
            if (visita.getEstado() == EstadoVisita.CUENTA_PEDIDA) {
                throw new ErrorNegocioException(ErrorApp.VISITA_CON_CONSUMO);
            }
            OrdenesLeidas leidas = leerOrdenes(t, visita, ordenIds);
            EstadoVisita estadoFinal = ReglasVisita.estadoAlTerminar(leidas.estados);
            leidas.cancelarRecibidas(t);

            Map<String, Object> visitaTerminada = new HashMap<>();
            visitaTerminada.put("estado", estadoFinal.name());
            visitaTerminada.put("horaSalida", FieldValue.serverTimestamp());
            t.update(visitaRef, visitaTerminada);

            if (mesaEsDeEstaVisita) {
                t.update(mesaRef, mesaLibre());
            }
            return estadoFinal;
        });
        Tareas.entregar(tarea, callback);
    }

    /**
     * Transacción de "Pedir la cuenta" (cliente). Relee la visita y sus órdenes, aplica
     * {@link ReglasVisita#validarPedirCuenta}, cancela lo que la cocina no empezó y deja la visita en
     * CUENTA_PEDIDA. La mesa sigue ocupada hasta que el mesero o el admin cobre.
     *
     * @return el total a pagar (solo lo entregado)
     */
    public void pedirCuenta(String visitaId, String clienteUid, List<String> ordenIds,
                            ResultadoCallback<Long> callback) {
        DocumentReference visitaRef = remote.visita(visitaId);
        Task<Long> tarea = remote.db().runTransaction(t -> {
            DocumentSnapshot visitaDoc = t.get(visitaRef);
            Visita visita = visitaDoc.exists() ? visitaDoc.toObject(Visita.class) : null;
            if (visita == null) {
                throw new ErrorNegocioException(ErrorApp.VISITA_NO_ACTIVA);
            }
            if (!clienteUid.equals(visita.getClienteUid())) {
                throw new ErrorNegocioException(ErrorApp.SIN_PERMISO);
            }
            if (visita.getEstado() == EstadoVisita.ACTIVA) {
                // Las órdenes solo se leen si la visita sigue activa (si no, el error ya está claro).
                OrdenesLeidas leidas = leerOrdenes(t, visita, ordenIds);
                ReglasVisita.validarPedirCuenta(visita.getEstado(), leidas.estados);
                leidas.cancelarRecibidas(t);
                Map<String, Object> cuenta = new HashMap<>();
                cuenta.put("estado", EstadoVisita.CUENTA_PEDIDA.name());
                cuenta.put("horaCuenta", FieldValue.serverTimestamp());
                t.update(visitaRef, cuenta);
                return ReglasVisita.totalACobrar(leidas.ordenes);
            }
            ReglasVisita.validarPedirCuenta(visita.getEstado(), new ArrayList<>());
            return 0L;
        });
        Tareas.entregar(tarea, callback);
    }

    /**
     * Transacción de "Cobrar" (mesero o admin). Relee la visita, su mesa y sus órdenes, aplica
     * {@link ReglasVisita#validarCobro}, cancela lo que la cocina no empezó (solo puede haber si el
     * admin cobra sin que el cliente pidiera la cuenta), cierra la visita con la forma de pago y el
     * total, y libera la mesa.
     *
     * @return el total cobrado
     */
    public void cobrar(String visitaId, String empleadoUid, boolean esAdmin, List<String> ordenIds,
                       FormaPago formaPago, ResultadoCallback<Long> callback) {
        DocumentReference visitaRef = remote.visita(visitaId);
        Task<Long> tarea = remote.db().runTransaction(t -> {
            DocumentSnapshot visitaDoc = t.get(visitaRef);
            Visita visita = visitaDoc.exists() ? visitaDoc.toObject(Visita.class) : null;
            if (visita == null) {
                throw new ErrorNegocioException(ErrorApp.VISITA_NO_ACTIVA);
            }
            if (visita.getEstado() == null || visita.getEstado().esFinal()) {
                throw new ErrorNegocioException(ErrorApp.CUENTA_YA_COBRADA);
            }
            DocumentReference mesaRef = mesaRemote.mesa(visita.getMesaNumero());
            DocumentSnapshot mesaDoc = t.get(mesaRef);
            Mesa mesa = mesaDoc.exists() ? mesaDoc.toObject(Mesa.class) : null;

            OrdenesLeidas leidas = leerOrdenes(t, visita, ordenIds);
            ReglasVisita.validarCobro(visita.getEstado(), esAdmin, leidas.estados);
            long total = ReglasVisita.totalACobrar(leidas.ordenes);

            leidas.cancelarRecibidas(t);
            Map<String, Object> cobrada = new HashMap<>();
            cobrada.put("estado", EstadoVisita.CERRADA.name());
            cobrada.put("horaSalida", FieldValue.serverTimestamp());
            cobrada.put("formaPago", formaPago.name());
            cobrada.put("totalCobradoCentavos", total);
            cobrada.put("cobradoPor", empleadoUid);
            t.update(visitaRef, cobrada);

            if (mesa != null && visitaId.equals(mesa.getVisitaActivaId())) {
                t.update(mesaRef, mesaLibre());
            }
            return total;
        });
        Tareas.entregar(tarea, callback);
    }

    /** Visitas que pidieron la cuenta y esperan que se les cobre, en tiempo real (mesero y admin). */
    public LiveData<Resultado<List<Visita>>> escucharCuentasPedidas() {
        return new ConsultaLiveData<>(remote.cuentasPedidas(), Visita.class, Comparadores.VISITA_POR_HORA_CUENTA);
    }

    /** Visitas que salieron desde una fecha, en tiempo real (cobros del día en el panel del admin). */
    public LiveData<Resultado<List<Visita>>> escucharTerminadasDesde(Date desde) {
        return new ConsultaLiveData<>(remote.terminadasDesdeConsulta(desde), Visita.class);
    }

    /** Visitas que salieron desde una fecha (para sumar lo cobrado en efectivo y con tarjeta). */
    public void obtenerTerminadasDesde(Date desde, ResultadoCallback<List<Visita>> callback) {
        Tareas.entregar(remote.terminadasDesde(desde), consulta -> consulta.toObjects(Visita.class), callback);
    }

    /** Órdenes de la visita leídas dentro de una transacción. */
    private static final class OrdenesLeidas {
        final List<Orden> ordenes = new ArrayList<>();
        final List<EstadoOrden> estados = new ArrayList<>();
        final List<DocumentReference> recibidas = new ArrayList<>();

        /** Lo que la cocina no empezó no se prepara ni se cobra. */
        void cancelarRecibidas(Transaction t) {
            for (DocumentReference ordenRef : recibidas) {
                t.update(ordenRef, "estado", EstadoOrden.CANCELADA.name());
            }
        }
    }

    /**
     * Lee cada orden de la visita. Firestore no permite consultas dentro de una transacción, así que
     * se reciben los IDs; si llegó un pedido nuevo mientras tanto, se pide reintentar.
     */
    private OrdenesLeidas leerOrdenes(Transaction t, Visita visita, List<String> ordenIds)
            throws FirebaseFirestoreException {
        if (visita.getCantidadOrdenes() != ordenIds.size()) {
            throw new ErrorNegocioException(ErrorApp.DATOS_DESACTUALIZADOS);
        }
        OrdenesLeidas leidas = new OrdenesLeidas();
        for (String ordenId : ordenIds) {
            DocumentReference ordenRef = ordenRemote.orden(ordenId);
            DocumentSnapshot ordenDoc = t.get(ordenRef);
            Orden orden = ordenDoc.exists() ? ordenDoc.toObject(Orden.class) : null;
            if (orden == null || orden.getEstado() == null) {
                throw new ErrorNegocioException(ErrorApp.DATOS_DESACTUALIZADOS);
            }
            leidas.ordenes.add(orden);
            leidas.estados.add(orden.getEstado());
            if (orden.getEstado() == EstadoOrden.RECIBIDA) {
                leidas.recibidas.add(ordenRef);
            }
        }
        return leidas;
    }

    /**
     * Libera una mesa cuya visita ya no existe (caso raro: datos borrados a mano en la consola).
     * Solo la libera si sigue apuntando a la visita indicada, para no pisar una ocupación nueva.
     */
    public void liberarMesaSinVisita(int numeroMesa, String visitaIdEsperado, ResultadoCallback<Void> callback) {
        DocumentReference mesaRef = mesaRemote.mesa(numeroMesa);
        Task<Void> tarea = remote.db().runTransaction(t -> {
            DocumentSnapshot mesaDoc = t.get(mesaRef);
            Mesa mesa = mesaDoc.exists() ? mesaDoc.toObject(Mesa.class) : null;
            if (mesa == null) {
                throw new ErrorNegocioException(ErrorApp.MESA_INEXISTENTE);
            }
            String actual = mesa.getVisitaActivaId();
            boolean sinCambios = actual == null ? visitaIdEsperado == null : actual.equals(visitaIdEsperado);
            if (!sinCambios) {
                throw new ErrorNegocioException(ErrorApp.DATOS_DESACTUALIZADOS);
            }
            t.update(mesaRef, mesaLibre());
            return null;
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
