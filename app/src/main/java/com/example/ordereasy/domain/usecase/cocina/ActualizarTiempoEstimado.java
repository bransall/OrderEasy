package com.example.ordereasy.domain.usecase.cocina;

import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.repository.OrdenRepository;
import com.example.ordereasy.domain.usecase.personal.SesionDePersonal;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

/**
 * Detalle de orden (Cocinando) → campo "Tiempo estimado (minutos)".
 * Los minutos se cuentan desde que empezó la preparación: si empezó hace 10 min y faltan 5,
 * el total es 15. El seguimiento del cliente se actualiza al momento.
 */
public class ActualizarTiempoEstimado {

    private final OrdenRepository ordenes;
    private final SesionDePersonal sesion;

    public ActualizarTiempoEstimado(OrdenRepository ordenes, SesionDePersonal sesion) {
        this.ordenes = ordenes;
        this.sesion = sesion;
    }

    public void ejecutar(String ordenId, int minutosTotales, ResultadoCallback<Orden> callback) {
        if (sesion.uidSiEstaEn(Rol.COCINA) == null) {
            callback.alCompletar(Resultado.error(ErrorApp.SESION_EXPIRADA));
            return;
        }
        ordenes.actualizarMinutos(ordenId, Rol.COCINA, minutosTotales, callback);
    }
}
