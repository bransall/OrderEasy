package com.example.ordereasy.domain.reglas;

import com.example.ordereasy.data.enums.EstadoOrden;
import com.example.ordereasy.data.enums.EstadoVisita;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.ErrorNegocioException;

import java.util.List;

/**
 * Reglas para cerrar una visita. Hay dos caminos:
 * - Sin consumo (no se le entregó nada): "Terminar visita" libera la mesa al momento.
 * - Con consumo: el cliente pide la cuenta y la mesa se libera cuando el mesero o el admin cobra.
 * En ambos, lo que la cocina aún no empezó (RECIBIDA) se cancela y no se cobra, y si algo se
 * está cocinando o está listo hay que esperar a que se entregue.
 */
public final class ReglasVisita {

    private ReglasVisita() {
    }

    /**
     * "Terminar visita" (cliente) o "Liberar mesa" (admin): solo sin consumo.
     *
     * @return siempre CANCELADA (terminó sin pasar por caja)
     * @throws ErrorNegocioException VISITA_NO_TERMINABLE si algo se cocina o está listo;
     *                               VISITA_CON_CONSUMO si ya se entregó algo (hay que cobrar)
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
        if (huboEntrega) {
            throw new ErrorNegocioException(ErrorApp.VISITA_CON_CONSUMO);
        }
        return EstadoVisita.CANCELADA;
    }

    /**
     * "Pedir la cuenta": todo lo pedido debe estar entregado (o sin empezar, y entonces se cancela)
     * y debe haber al menos una orden entregada.
     *
     * @throws ErrorNegocioException CUENTA_YA_PEDIDA, VISITA_NO_ACTIVA, CUENTA_CON_PEDIDOS_EN_CURSO
     *                               o CUENTA_SIN_CONSUMO
     */
    public static void validarPedirCuenta(EstadoVisita visita, List<EstadoOrden> estadosDeOrdenes) {
        if (visita == EstadoVisita.CUENTA_PEDIDA) {
            throw new ErrorNegocioException(ErrorApp.CUENTA_YA_PEDIDA);
        }
        if (visita != EstadoVisita.ACTIVA) {
            throw new ErrorNegocioException(ErrorApp.VISITA_NO_ACTIVA);
        }
        boolean huboEntrega = false;
        for (EstadoOrden estado : estadosDeOrdenes) {
            if (estado.impideTerminarVisita()) {
                throw new ErrorNegocioException(ErrorApp.CUENTA_CON_PEDIDOS_EN_CURSO);
            }
            if (estado == EstadoOrden.ENTREGADA) {
                huboEntrega = true;
            }
        }
        if (!huboEntrega) {
            throw new ErrorNegocioException(ErrorApp.CUENTA_SIN_CONSUMO);
        }
    }

    /**
     * "Cobrar": el mesero cobra cuentas pedidas; el admin también puede cobrar una visita activa
     * (por ejemplo, si el cliente pagó sin tocar "Pedir la cuenta").
     *
     * @throws ErrorNegocioException CUENTA_YA_COBRADA, CUENTA_NO_PEDIDA, COBRO_CON_PEDIDOS_EN_CURSO
     *                               o COBRO_SIN_CONSUMO
     */
    public static void validarCobro(EstadoVisita visita, boolean esAdmin, List<EstadoOrden> estadosDeOrdenes) {
        if (visita == null || visita.esFinal()) {
            throw new ErrorNegocioException(ErrorApp.CUENTA_YA_COBRADA);
        }
        if (visita == EstadoVisita.ACTIVA && !esAdmin) {
            throw new ErrorNegocioException(ErrorApp.CUENTA_NO_PEDIDA);
        }
        boolean huboEntrega = false;
        for (EstadoOrden estado : estadosDeOrdenes) {
            if (estado.impideTerminarVisita()) {
                throw new ErrorNegocioException(ErrorApp.COBRO_CON_PEDIDOS_EN_CURSO);
            }
            if (estado == EstadoOrden.ENTREGADA) {
                huboEntrega = true;
            }
        }
        if (!huboEntrega) {
            throw new ErrorNegocioException(ErrorApp.COBRO_SIN_CONSUMO);
        }
    }

    /** Lo que se cobra: solo las órdenes ENTREGADAS (las canceladas y las no empezadas no). */
    public static long totalACobrar(List<Orden> ordenes) {
        long total = 0;
        if (ordenes != null) {
            for (Orden orden : ordenes) {
                if (orden.getEstado() == EstadoOrden.ENTREGADA) {
                    total += orden.getTotalCentavos();
                }
            }
        }
        return total;
    }

    /** Lo pedido que todavía no se entrega (RECIBIDA, COCINANDO o LISTA): aún no se suma a la cuenta. */
    public static long totalPendiente(List<Orden> ordenes) {
        long total = 0;
        if (ordenes != null) {
            for (Orden orden : ordenes) {
                EstadoOrden e = orden.getEstado();
                if (e == EstadoOrden.RECIBIDA || e == EstadoOrden.COCINANDO || e == EstadoOrden.LISTA) {
                    total += orden.getTotalCentavos();
                }
            }
        }
        return total;
    }

    /** Si ya se le entregó algo (decide entre "Terminar visita" y "Pedir la cuenta"). */
    public static boolean tieneConsumo(List<Orden> ordenes) {
        return totalACobrar(ordenes) > 0;
    }
}
