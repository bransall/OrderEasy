package com.example.ordereasy.data.repository;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.model.DatosRestaurante;
import com.example.ordereasy.data.remote.ConfiguracionRemote;
import com.example.ordereasy.data.remote.DocumentoLiveData;
import com.example.ordereasy.session.PreferenciasRestaurante;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

import java.util.HashMap;
import java.util.Map;

/** Datos del restaurante (su nombre): en Firestore y con una copia en el teléfono. */
public class RestauranteRepository {

    private final ConfiguracionRemote remote;
    private final PreferenciasRestaurante copiaLocal;

    public RestauranteRepository(ConfiguracionRemote remote, PreferenciasRestaurante copiaLocal) {
        this.remote = remote;
        this.copiaLocal = copiaLocal;
    }

    /** En tiempo real. Si nunca se configuró, llega éxito con dato null. */
    public LiveData<Resultado<DatosRestaurante>> escuchar() {
        return new DocumentoLiveData<>(remote.restaurante(), DatosRestaurante.class);
    }

    public String nombreGuardado() {
        return copiaLocal.getNombre();
    }

    public void recordarNombre(String nombre) {
        copiaLocal.guardarNombre(nombre);
    }

    /** Guarda el nombre (solo el admin tiene permiso) y actualiza la copia local. */
    public void guardarNombre(String nombre, ResultadoCallback<Void> callback) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("nombre", nombre);
        Tareas.entregar(remote.restaurante().set(datos), r -> {
            if (r.esExito()) {
                copiaLocal.guardarNombre(nombre);
            }
            callback.alCompletar(r);
        });
    }
}
