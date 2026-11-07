package com.example.ordereasy.data.repository;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.model.CodigoMesa;
import com.example.ordereasy.data.model.Mesa;
import com.example.ordereasy.data.remote.ConsultaLiveData;
import com.example.ordereasy.data.remote.MesaRemote;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

import java.util.List;

/**
 * Mesas y sus códigos.
 * Las operaciones que cambian el estado de una mesa (ocupar, liberar, crear con código)
 * se agregan junto con sus casos de uso, porque deben ser transacciones.
 */
public class MesaRepository {

    private final MesaRemote remote;

    public MesaRepository(MesaRemote remote) {
        this.remote = remote;
    }

    MesaRemote remote() {
        return remote;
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
}
