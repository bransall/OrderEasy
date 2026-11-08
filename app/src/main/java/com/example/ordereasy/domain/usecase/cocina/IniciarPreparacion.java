package com.example.ordereasy.domain.usecase.cocina;

import com.example.ordereasy.data.enums.EstadoOrden;
import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.repository.OrdenRepository;
import com.example.ordereasy.domain.usecase.personal.SesionDePersonal;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

/** Detalle de orden (Recibida) → "Iniciar preparación" + minutos estimados → COCINANDO. */
public class IniciarPreparacion {

    private final OrdenRepository ordenes;
    private final SesionDePersonal sesion;

    public IniciarPreparacion(OrdenRepository ordenes, SesionDePersonal sesion) {
        this.ordenes = ordenes;
        this.sesion = sesion;
    }

    public void ejecutar(String ordenId, int minutosEstimados, ResultadoCallback<Orden> callback) {
        String uid = sesion.uidSiEstaEn(Rol.COCINA);
        if (uid == null) {
            callback.alCompletar(Resultado.error(ErrorApp.SESION_EXPIRADA));
            return;
        }
        ordenes.cambiarEstado(ordenId, EstadoOrden.COCINANDO, Rol.COCINA, uid, minutosEstimados, callback);
    }
}
