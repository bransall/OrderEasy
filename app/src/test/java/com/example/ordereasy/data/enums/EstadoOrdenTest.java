package com.example.ordereasy.data.enums;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class EstadoOrdenTest {

    @Test
    public void avanzaSoloAlSiguienteEstado() {
        assertTrue(EstadoOrden.RECIBIDA.puedeCambiarA(EstadoOrden.COCINANDO));
        assertTrue(EstadoOrden.COCINANDO.puedeCambiarA(EstadoOrden.LISTA));
        assertTrue(EstadoOrden.LISTA.puedeCambiarA(EstadoOrden.ENTREGADA));
    }

    @Test
    public void noSePuedeSaltarNiRetroceder() {
        assertFalse(EstadoOrden.RECIBIDA.puedeCambiarA(EstadoOrden.LISTA));
        assertFalse(EstadoOrden.RECIBIDA.puedeCambiarA(EstadoOrden.ENTREGADA));
        assertFalse(EstadoOrden.LISTA.puedeCambiarA(EstadoOrden.COCINANDO));
        assertFalse(EstadoOrden.COCINANDO.puedeCambiarA(EstadoOrden.RECIBIDA));
        assertFalse(EstadoOrden.RECIBIDA.puedeCambiarA(EstadoOrden.RECIBIDA));
        assertFalse(EstadoOrden.RECIBIDA.puedeCambiarA(null));
    }

    @Test
    public void soloUnaOrdenRecibidaSePuedeCancelar() {
        assertTrue(EstadoOrden.RECIBIDA.puedeCambiarA(EstadoOrden.CANCELADA));
        assertFalse(EstadoOrden.COCINANDO.puedeCambiarA(EstadoOrden.CANCELADA));
        assertFalse(EstadoOrden.LISTA.puedeCambiarA(EstadoOrden.CANCELADA));
        assertFalse(EstadoOrden.ENTREGADA.puedeCambiarA(EstadoOrden.CANCELADA));
    }

    @Test
    public void losEstadosFinalesNoAvanzan() {
        assertNull(EstadoOrden.ENTREGADA.siguiente());
        assertNull(EstadoOrden.CANCELADA.siguiente());
        for (EstadoOrden nuevo : EstadoOrden.values()) {
            assertFalse(EstadoOrden.ENTREGADA.puedeCambiarA(nuevo));
            assertFalse(EstadoOrden.CANCELADA.puedeCambiarA(nuevo));
        }
    }

    @Test
    public void rolResponsableDeCadaCambio() {
        assertEquals(Rol.COCINA, EstadoOrden.COCINANDO.rolResponsable());
        assertEquals(Rol.COCINA, EstadoOrden.LISTA.rolResponsable());
        assertEquals(Rol.MESERO, EstadoOrden.ENTREGADA.rolResponsable());
        assertNull(EstadoOrden.CANCELADA.rolResponsable());
        assertNull(EstadoOrden.RECIBIDA.rolResponsable());
    }

    @Test
    public void estadosQueImpidenTerminarLaVisita() {
        assertFalse(EstadoOrden.RECIBIDA.impideTerminarVisita());
        assertTrue(EstadoOrden.COCINANDO.impideTerminarVisita());
        assertTrue(EstadoOrden.LISTA.impideTerminarVisita());
        assertFalse(EstadoOrden.ENTREGADA.impideTerminarVisita());
        assertFalse(EstadoOrden.CANCELADA.impideTerminarVisita());
    }
}
