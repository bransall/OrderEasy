package com.example.ordereasy.domain.reglas;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.example.ordereasy.data.enums.EstadoOrden;
import com.example.ordereasy.data.enums.EstadoVisita;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.ErrorNegocioException;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ReglasVisitaTest {

    private static final List<EstadoOrden> SOLO_ENTREGADA = Collections.singletonList(EstadoOrden.ENTREGADA);

    private interface Accion {
        void ejecutar();
    }

    private static void esperarError(ErrorApp esperado, Accion accion) {
        try {
            accion.ejecutar();
            fail("Debía rechazar con " + esperado);
        } catch (ErrorNegocioException e) {
            assertEquals(esperado, e.getError());
        }
    }

    private static Orden orden(EstadoOrden estado, long total) {
        Orden o = new Orden();
        o.setEstado(estado);
        o.setTotalCentavos(total);
        return o;
    }

    // ---- Terminar visita / Liberar mesa (sin consumo)

    @Test
    public void sinOrdenesOSoloRecibidasSeTerminaSinPasarPorCaja() {
        assertEquals(EstadoVisita.CANCELADA, ReglasVisita.estadoAlTerminar(Collections.emptyList()));
        assertEquals(EstadoVisita.CANCELADA, ReglasVisita.estadoAlTerminar(
                Arrays.asList(EstadoOrden.RECIBIDA, EstadoOrden.CANCELADA)));
    }

    @Test
    public void conAlgoEntregadoNoSePuedeTerminarHayQuePagar() {
        esperarError(ErrorApp.VISITA_CON_CONSUMO, () -> ReglasVisita.estadoAlTerminar(
                Arrays.asList(EstadoOrden.ENTREGADA, EstadoOrden.RECIBIDA)));
    }

    @Test
    public void noSePuedeTerminarConOrdenesEnPreparacionOListas() {
        for (EstadoOrden bloqueante : Arrays.asList(EstadoOrden.COCINANDO, EstadoOrden.LISTA)) {
            esperarError(ErrorApp.VISITA_NO_TERMINABLE, () -> ReglasVisita.estadoAlTerminar(
                    Collections.singletonList(bloqueante)));
        }
    }

    // ---- Pedir la cuenta

    @Test
    public void pideLaCuentaConTodoEntregadoAunqueHayaRecibidasOCanceladas() {
        ReglasVisita.validarPedirCuenta(EstadoVisita.ACTIVA,
                Arrays.asList(EstadoOrden.ENTREGADA, EstadoOrden.RECIBIDA, EstadoOrden.CANCELADA));
    }

    @Test
    public void noPideLaCuentaSiAlgoSeCocinaOEstaListo() {
        for (EstadoOrden bloqueante : Arrays.asList(EstadoOrden.COCINANDO, EstadoOrden.LISTA)) {
            esperarError(ErrorApp.CUENTA_CON_PEDIDOS_EN_CURSO, () -> ReglasVisita.validarPedirCuenta(
                    EstadoVisita.ACTIVA, Arrays.asList(EstadoOrden.ENTREGADA, bloqueante)));
        }
    }

    @Test
    public void sinConsumoNoHayCuentaQuePedir() {
        esperarError(ErrorApp.CUENTA_SIN_CONSUMO, () -> ReglasVisita.validarPedirCuenta(
                EstadoVisita.ACTIVA, Arrays.asList(EstadoOrden.RECIBIDA, EstadoOrden.CANCELADA)));
    }

    @Test
    public void laCuentaSePideUnaSolaVezYSoloConVisitaActiva() {
        esperarError(ErrorApp.CUENTA_YA_PEDIDA, () -> ReglasVisita.validarPedirCuenta(
                EstadoVisita.CUENTA_PEDIDA, SOLO_ENTREGADA));
        esperarError(ErrorApp.VISITA_NO_ACTIVA, () -> ReglasVisita.validarPedirCuenta(
                EstadoVisita.CERRADA, SOLO_ENTREGADA));
    }

    // ---- Cobrar

    @Test
    public void meseroYAdminCobranCuentasPedidas() {
        ReglasVisita.validarCobro(EstadoVisita.CUENTA_PEDIDA, false, SOLO_ENTREGADA);
        ReglasVisita.validarCobro(EstadoVisita.CUENTA_PEDIDA, true, SOLO_ENTREGADA);
    }

    @Test
    public void soloElAdminCobraUnaVisitaQueNoPidioLaCuenta() {
        ReglasVisita.validarCobro(EstadoVisita.ACTIVA, true,
                Arrays.asList(EstadoOrden.ENTREGADA, EstadoOrden.RECIBIDA));
        esperarError(ErrorApp.CUENTA_NO_PEDIDA, () ->
                ReglasVisita.validarCobro(EstadoVisita.ACTIVA, false, SOLO_ENTREGADA));
    }

    @Test
    public void noSeCobraDosVecesNiConPedidosEnCursoNiSinConsumo() {
        esperarError(ErrorApp.CUENTA_YA_COBRADA, () ->
                ReglasVisita.validarCobro(EstadoVisita.CERRADA, true, SOLO_ENTREGADA));
        esperarError(ErrorApp.COBRO_CON_PEDIDOS_EN_CURSO, () -> ReglasVisita.validarCobro(
                EstadoVisita.ACTIVA, true, Arrays.asList(EstadoOrden.ENTREGADA, EstadoOrden.COCINANDO)));
        esperarError(ErrorApp.COBRO_SIN_CONSUMO, () -> ReglasVisita.validarCobro(
                EstadoVisita.CUENTA_PEDIDA, false, Collections.singletonList(EstadoOrden.CANCELADA)));
    }

    @Test
    public void elTotalSoloSumaLoEntregado() {
        List<Orden> ordenes = Arrays.asList(
                orden(EstadoOrden.ENTREGADA, 925),
                orden(EstadoOrden.ENTREGADA, 350),
                orden(EstadoOrden.CANCELADA, 1000),
                orden(EstadoOrden.COCINANDO, 400),
                orden(EstadoOrden.RECIBIDA, 100));
        assertEquals(1275, ReglasVisita.totalACobrar(ordenes));
        assertEquals(500, ReglasVisita.totalPendiente(ordenes));
        assertTrue(ReglasVisita.tieneConsumo(ordenes));
        assertFalse(ReglasVisita.tieneConsumo(Collections.singletonList(orden(EstadoOrden.RECIBIDA, 100))));
        assertEquals(0, ReglasVisita.totalACobrar(null));
    }

    @Test
    public void soloCerradaYCanceladaSonFinales() {
        assertFalse(EstadoVisita.ACTIVA.esFinal());
        assertFalse(EstadoVisita.CUENTA_PEDIDA.esFinal());
        assertTrue(EstadoVisita.CERRADA.esFinal());
        assertTrue(EstadoVisita.CANCELADA.esFinal());
    }
}
