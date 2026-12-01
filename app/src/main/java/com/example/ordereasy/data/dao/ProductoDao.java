package com.example.ordereasy.data.dao;

import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.util.ResultadoCallback;

/**
 * Patrón DAO: operaciones de escritura sobre los productos del menú. La implementación
 * {@link ProductoDaoRest} las hace a través de la API REST de EasyOrder (AWS).
 * La lectura en tiempo real del menú sigue en MenuRepository (Firestore con caché local).
 */
public interface ProductoDao {

    void crear(Producto datos, ResultadoCallback<Producto> callback);

    /** Si {@code datos.getFotoUrl()} es null, la API conserva la foto que tenía. */
    void actualizar(String id, Producto datos, ResultadoCallback<Producto> callback);

    void cambiarDisponibilidad(String id, boolean disponible, ResultadoCallback<Void> callback);

    void eliminar(String id, ResultadoCallback<Void> callback);
}
