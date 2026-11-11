package com.example.ordereasy.domain.usecase.cliente;

import com.example.ordereasy.data.enums.EstadoVisita;
import com.example.ordereasy.data.repository.AuthRepository;
import com.example.ordereasy.data.repository.CarritoRepository;
import com.example.ordereasy.data.repository.OrdenRepository;
import com.example.ordereasy.data.repository.VisitaRepository;
import com.example.ordereasy.session.SesionCliente;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

/**
 * Seguimiento → "Terminar visita" (solo SIN consumo; con consumo se usa {@link PedirCuenta}).
 * - Si alguna orden está COCINANDO o LISTA: no se permite (VISITA_NO_TERMINABLE).
 * - Si ya se le entregó algo: hay que pedir la cuenta y pagar (VISITA_CON_CONSUMO).
 * - Si no: cancela las RECIBIDAS, cierra la visita y libera la mesa, todo en una transacción.
 * Al terminar se borran la visita y el carrito del teléfono.
 */
public class TerminarVisita {

    private final AuthRepository auth;
    private final OrdenRepository ordenes;
    private final VisitaRepository visitas;
    private final SesionCliente sesion;
    private final CarritoRepository carrito;

    public TerminarVisita(AuthRepository auth, OrdenRepository ordenes, VisitaRepository visitas,
                          SesionCliente sesion, CarritoRepository carrito) {
        this.auth = auth;
        this.ordenes = ordenes;
        this.visitas = visitas;
        this.sesion = sesion;
        this.carrito = carrito;
    }

    /** Devuelve cómo quedó la visita (CANCELADA: terminó sin consumo). */
    public void ejecutar(ResultadoCallback<EstadoVisita> callback) {
        String uid = auth.uidActual();
        if (!sesion.hayVisita() || uid == null) {
            olvidarVisita();
            callback.alCompletar(Resultado.error(ErrorApp.VISITA_NO_ACTIVA));
            return;
        }
        String visitaId = sesion.getVisitaId();

        ordenes.obtenerIdsDeVisita(visitaId, uid, ids -> {
            if (!ids.esExito()) {
                callback.alCompletar(Resultado.error(ids.getError()));
                return;
            }
            visitas.terminar(visitaId, uid, ids.getDato(), r -> {
                if (r.esExito() || r.getError() == ErrorApp.VISITA_NO_ACTIVA) {
                    olvidarVisita();
                }
                callback.alCompletar(r);
            });
        });
    }

    private void olvidarVisita() {
        sesion.limpiar();
        carrito.vaciar(null);
    }
}
