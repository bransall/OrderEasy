package com.example.ordereasy.domain.usecase.mesero;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.enums.FormaPago;
import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.model.Visita;
import com.example.ordereasy.data.repository.OrdenRepository;
import com.example.ordereasy.data.repository.VisitaRepository;
import com.example.ordereasy.domain.usecase.personal.SesionDePersonal;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

import java.util.List;

/**
 * Pantalla "Cobrar cuenta": la usan el mesero (cuentas pedidas) y el admin (desde Gestión de mesas,
 * también si el cliente no tocó "Pedir la cuenta"). Al cobrar se guarda la forma de pago y el total,
 * y la mesa queda libre.
 */
public class CobrarCuenta {

    private final VisitaRepository visitas;
    private final OrdenRepository ordenes;
    private final SesionDePersonal sesion;

    public CobrarCuenta(VisitaRepository visitas, OrdenRepository ordenes, SesionDePersonal sesion) {
        this.visitas = visitas;
        this.ordenes = ordenes;
        this.sesion = sesion;
    }

    public LiveData<Resultado<Visita>> visita(String visitaId) {
        return visitas.escuchar(visitaId);
    }

    /** Órdenes de la visita, la más antigua primero, para el detalle de la cuenta. */
    public LiveData<Resultado<List<Orden>>> ordenes(String visitaId) {
        return ordenes.escucharDeVisitaComoPersonal(visitaId);
    }

    /** @return el total cobrado */
    public void ejecutar(String visitaId, FormaPago formaPago, ResultadoCallback<Long> callback) {
        String uid = sesion.uidSiEstaEn(Rol.MESERO);
        boolean esAdmin = false;
        if (uid == null) {
            uid = sesion.uidSiEstaEn(Rol.ADMIN);
            esAdmin = uid != null;
        }
        if (uid == null) {
            callback.alCompletar(Resultado.error(ErrorApp.SESION_EXPIRADA));
            return;
        }
        if (formaPago == null) {
            callback.alCompletar(Resultado.error(ErrorApp.FORMA_PAGO_REQUERIDA));
            return;
        }
        String empleado = uid;
        boolean admin = esAdmin;
        ordenes.obtenerIdsDeVisitaComoPersonal(visitaId, ids -> {
            if (!ids.esExito()) {
                callback.alCompletar(Resultado.error(ids.getError()));
                return;
            }
            visitas.cobrar(visitaId, empleado, admin, ids.getDato(), formaPago, callback);
        });
    }
}
