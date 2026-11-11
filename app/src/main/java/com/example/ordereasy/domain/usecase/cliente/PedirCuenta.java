package com.example.ordereasy.domain.usecase.cliente;

import com.example.ordereasy.data.repository.AuthRepository;
import com.example.ordereasy.data.repository.OrdenRepository;
import com.example.ordereasy.data.repository.VisitaRepository;
import com.example.ordereasy.session.SesionCliente;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

/**
 * Seguimiento → "Pedir la cuenta" (solo si ya se le entregó algo).
 * - Si algo se cocina o está listo: hay que esperar (CUENTA_CON_PEDIDOS_EN_CURSO).
 * - Lo que la cocina no empezó se cancela y no se cobra.
 * - La visita queda en CUENTA_PEDIDA y la mesa sigue ocupada hasta que el mesero o el admin cobre;
 *   el teléfono se entera del cobro escuchando la visita.
 * La visita NO se borra del teléfono aquí: el cliente sigue viendo su total mientras espera.
 */
public class PedirCuenta {

    private final AuthRepository auth;
    private final OrdenRepository ordenes;
    private final VisitaRepository visitas;
    private final SesionCliente sesion;

    public PedirCuenta(AuthRepository auth, OrdenRepository ordenes, VisitaRepository visitas,
                       SesionCliente sesion) {
        this.auth = auth;
        this.ordenes = ordenes;
        this.visitas = visitas;
        this.sesion = sesion;
    }

    /** Devuelve el total a pagar (lo entregado). Si ya la había pedido, no es un error. */
    public void ejecutar(ResultadoCallback<Long> callback) {
        String uid = auth.uidActual();
        if (!sesion.hayVisita() || uid == null) {
            callback.alCompletar(Resultado.error(ErrorApp.VISITA_NO_ACTIVA));
            return;
        }
        String visitaId = sesion.getVisitaId();
        ordenes.obtenerIdsDeVisita(visitaId, uid, ids -> {
            if (!ids.esExito()) {
                callback.alCompletar(Resultado.error(ids.getError()));
                return;
            }
            visitas.pedirCuenta(visitaId, uid, ids.getDato(), r -> callback.alCompletar(
                    r.getError() == ErrorApp.CUENTA_YA_PEDIDA ? Resultado.exito(null) : r));
        });
    }
}
