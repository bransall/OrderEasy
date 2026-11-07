package com.example.ordereasy.domain.reglas;

import com.example.ordereasy.data.enums.EstadoOrden;
import com.example.ordereasy.data.enums.EstadoVisita;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.ErrorNegocioException;

import java.util.List;

/** Reglas para terminar una visita. */
public final class ReglasVisita {

    private ReglasVisita() {
    }

    /**
     * Decide cómo termina la visita según el estado de sus órdenes:
     * - si alguna está COCINANDO o LISTA, no se puede terminar;
     * - si alguna fue ENTREGADA, la visita queda CERRADA;
     * - si no se entregó nada, queda CANCELADA.
     * Las órdenes RECIBIDAS se cancelan al terminar.
     *
     * @throws ErrorNegocioException VISITA_NO_TERMINABLE
     */
    public static EstadoVisita estadoAlTerminar(List<EstadoOrden> estadosDeOrdenes) {
        boolean huboEntrega = false;
        for (EstadoOrden estado : estadosDeOrdenes) {
            if (estado.impideTerminarVisita()) {
                throw new ErrorNegocioException(ErrorApp.VISITA_NO_TERMINABLE);
            }
            if (estado == EstadoOrden.ENTREGADA) {
                huboEntrega = true;
            }
        }
        return huboEntrega ? EstadoVisita.CERRADA : EstadoVisita.CANCELADA;
    }
}
