package com.example.ordereasy.data.repository;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.model.CodigoMesa;
import com.example.ordereasy.data.model.Mesa;
import com.example.ordereasy.data.remote.ConsultaLiveData;
import com.example.ordereasy.data.remote.MesaRemote;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.ErrorNegocioException;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.List;

/**
 * Mesas y sus códigos. Ocupar y liberar una mesa están en VisitaRepository, porque cambian
 * la mesa y la visita en la misma transacción.
 */
public class MesaRepository {

    private final MesaRemote remote;

    public MesaRepository(MesaRemote remote) {
        this.remote = remote;
    }


    /** Devuelve la mesa, o éxito con null si no existe. Lo usa Registro de mesa para mostrar si está libre. */
    public void obtener(int numero, ResultadoCallback<Mesa> callback) {
        Tareas.entregar(remote.obtener(numero),
                doc -> doc.exists() ? doc.toObject(Mesa.class) : null, callback);
    }

    /** Todas las mesas en tiempo real, por número (Gestión de mesas y panel del admin). */
    public LiveData<Resultado<List<Mesa>>> escucharTodas() {
        return new ConsultaLiveData<>(remote.todas(), Mesa.class);
    }

    /** Código secreto de la mesa. Solo el admin tiene permiso de leerlo (para mostrar el QR). */
    public void obtenerCodigo(int numero, ResultadoCallback<CodigoMesa> callback) {
        Tareas.entregar(remote.obtenerCodigo(numero),
                doc -> doc.exists() ? doc.toObject(CodigoMesa.class) : null, callback);
    }

    // ---------- Escrituras del admin (Gestión de mesas) ----------

    /** Crea la mesa LIBRE y su código secreto, en una transacción. Rechaza números repetidos. */
    public void crear(int numero, String codigo, ResultadoCallback<Mesa> callback) {
        DocumentReference mesaRef = remote.mesa(numero);
        DocumentReference codigoRef = remote.codigo(numero);

        Task<Mesa> tarea = remote.db().runTransaction(t -> {
            if (t.get(mesaRef).exists()) {
                throw new ErrorNegocioException(ErrorApp.MESA_DUPLICADA);
            }
            Mesa mesa = new Mesa(numero);
            t.set(mesaRef, mesa);
            t.set(codigoRef, new CodigoMesa(codigo));
            mesa.setId(mesaRef.getId());
            return mesa;
        });
        Tareas.entregar(tarea, callback);
    }

    /**
     * Cambia el código de la mesa (si se sospecha que se filtró). El QR impreso deja de servir;
     * la visita que esté en curso no se ve afectada.
     */
    public void cambiarCodigo(int numero, String codigoNuevo, ResultadoCallback<Void> callback) {
        Tareas.entregar(remote.codigo(numero).set(new CodigoMesa(codigoNuevo)), callback);
    }

    /** Borra la mesa y su código. Solo si está libre. */
    public void eliminar(int numero, ResultadoCallback<Void> callback) {
        DocumentReference mesaRef = remote.mesa(numero);
        DocumentReference codigoRef = remote.codigo(numero);

        Task<Void> tarea = remote.db().runTransaction(t -> {
            DocumentSnapshot doc = t.get(mesaRef);
            if (!doc.exists()) {
                return null;
            }
            Mesa mesa = doc.toObject(Mesa.class);
            if (!mesa.estaLibre()) {
                throw new ErrorNegocioException(ErrorApp.MESA_CON_VISITA_ACTIVA);
            }
            t.delete(mesaRef);
            t.delete(codigoRef);
            return null;
        });
        Tareas.entregar(tarea, callback);
    }
}
