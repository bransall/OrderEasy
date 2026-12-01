package com.example.ordereasy.data.dao;

import com.example.ordereasy.util.ResultadoCallback;

/** Patrón DAO: administración de mesas. El código secreto lo genera el servidor y se devuelve. */
public interface MesaDao {

    /** Crea la mesa LIBRE y devuelve su código. */
    void crear(int numero, ResultadoCallback<String> callback);

    /** Genera un código nuevo (el QR impreso deja de servir) y lo devuelve. */
    void regenerarCodigo(int numero, ResultadoCallback<String> callback);

    /** Solo si está libre. */
    void eliminar(int numero, ResultadoCallback<Void> callback);
}
