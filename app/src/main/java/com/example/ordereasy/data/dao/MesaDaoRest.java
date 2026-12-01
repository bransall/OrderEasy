package com.example.ordereasy.data.dao;

import com.example.ordereasy.data.api.ApiEasyOrder;
import com.example.ordereasy.data.api.ClienteApi;
import com.example.ordereasy.data.api.Dtos;
import com.example.ordereasy.util.ResultadoCallback;

/** {@link MesaDao} sobre la API REST (POST/DELETE /mesas). */
public class MesaDaoRest implements MesaDao {

    private final ApiEasyOrder api;

    public MesaDaoRest(ApiEasyOrder api) {
        this.api = api;
    }

    @Override
    public void crear(int numero, ResultadoCallback<String> callback) {
        ClienteApi.entregar(api.crearMesa(new Dtos.NuevaMesa(numero)), m -> m.codigo, callback);
    }

    @Override
    public void regenerarCodigo(int numero, ResultadoCallback<String> callback) {
        ClienteApi.entregar(api.regenerarCodigo(numero), m -> m.codigo, callback);
    }

    @Override
    public void eliminar(int numero, ResultadoCallback<Void> callback) {
        ClienteApi.entregarSinDato(api.eliminarMesa(numero), callback);
    }
}
