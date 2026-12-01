package com.example.ordereasy.data.repository;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.dao.MesaDao;
import com.example.ordereasy.data.model.CodigoMesa;
import com.example.ordereasy.data.model.Mesa;
import com.example.ordereasy.data.remote.ConsultaLiveData;
import com.example.ordereasy.data.remote.MesaRemote;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

import java.util.List;

/**
 * Mesas y sus códigos. Ocupar y liberar una mesa están en VisitaRepository, porque cambian
 * la mesa y la visita en la misma transacción.
 */
public class MesaRepository {

    private final MesaRemote remote;
    private final MesaDao mesaDao;

    /**
     * @param remote  lecturas en tiempo real desde Firestore
     * @param mesaDao escrituras del admin a través de la API REST
     */
    public MesaRepository(MesaRemote remote, MesaDao mesaDao) {
        this.remote = remote;
        this.mesaDao = mesaDao;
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

    // ---------- Escrituras del admin (Gestión de mesas): API REST mediante el DAO ----------

    /** Crea la mesa LIBRE; el servidor genera su código secreto y lo devuelve. Rechaza números repetidos. */
    public void crear(int numero, ResultadoCallback<String> callback) {
        mesaDao.crear(numero, callback);
    }

    /**
     * Cambia el código de la mesa (si se sospecha que se filtró) y devuelve el nuevo. El QR impreso
     * deja de servir; la visita que esté en curso no se ve afectada.
     */
    public void regenerarCodigo(int numero, ResultadoCallback<String> callback) {
        mesaDao.regenerarCodigo(numero, callback);
    }

    /** Borra la mesa y su código. Solo si está libre. */
    public void eliminar(int numero, ResultadoCallback<Void> callback) {
        mesaDao.eliminar(numero, callback);
    }
}
