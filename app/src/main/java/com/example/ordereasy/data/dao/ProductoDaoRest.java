package com.example.ordereasy.data.dao;

import com.example.ordereasy.data.api.ApiEasyOrder;
import com.example.ordereasy.data.api.ClienteApi;
import com.example.ordereasy.data.api.Dtos;
import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.util.ResultadoCallback;

/** {@link ProductoDao} sobre la API REST (POST/PUT/PATCH/DELETE /productos). */
public class ProductoDaoRest implements ProductoDao {

    private final ApiEasyOrder api;

    public ProductoDaoRest(ApiEasyOrder api) {
        this.api = api;
    }

    @Override
    public void crear(Producto datos, ResultadoCallback<Producto> callback) {
        ClienteApi.entregar(api.crearProducto(aSolicitud(datos)), p -> p, callback);
    }

    @Override
    public void actualizar(String id, Producto datos, ResultadoCallback<Producto> callback) {
        ClienteApi.entregar(api.actualizarProducto(id, aSolicitud(datos)), p -> p, callback);
    }

    @Override
    public void cambiarDisponibilidad(String id, boolean disponible, ResultadoCallback<Void> callback) {
        ClienteApi.entregarSinDato(api.cambiarDisponibilidad(id, new Dtos.Disponibilidad(disponible)), callback);
    }

    @Override
    public void eliminar(String id, ResultadoCallback<Void> callback) {
        ClienteApi.entregarSinDato(api.eliminarProducto(id), callback);
    }

    private static Dtos.ProductoSolicitud aSolicitud(Producto p) {
        Dtos.ProductoSolicitud s = new Dtos.ProductoSolicitud();
        s.id = p.getId();
        s.nombre = p.getNombre();
        s.descripcion = p.getDescripcion();
        s.precioCentavos = p.getPrecioCentavos();
        s.categoriaId = p.getCategoriaId();
        s.fotoUrl = p.getFotoUrl();
        s.disponible = p.isDisponible();
        return s;
    }
}
