package com.example.ordereasy.domain.usecase.mesero;

import com.example.ordereasy.data.enums.EstadoOrden;
import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.repository.OrdenRepository;
import com.example.ordereasy.domain.usecase.personal.SesionDePersonal;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

/**
 * Detalle de entrega → "Marcar como entregada" → ENTREGADA.
 * La pantalla habilita el botón solo cuando el mesero marcó todos los productos del checklist;
 * esa revisión es visual y no se guarda.
 */
public class MarcarEntregada {

    private final OrdenRepository ordenes;
    private final SesionDePersonal sesion;

    public MarcarEntregada(OrdenRepository ordenes, SesionDePersonal sesion) {
        this.ordenes = ordenes;
        this.sesion = sesion;
    }

    public void ejecutar(String ordenId, ResultadoCallback<Orden> callback) {
        String uid = sesion.uidSiEstaEn(Rol.MESERO);
        if (uid == null) {
            callback.alCompletar(Resultado.error(ErrorApp.SESION_EXPIRADA));
            return;
        }
        ordenes.cambiarEstado(ordenId, EstadoOrden.ENTREGADA, Rol.MESERO, uid, null, callback);
    }
}
