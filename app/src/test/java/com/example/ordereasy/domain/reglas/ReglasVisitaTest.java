package com.example.ordereasy.domain.reglas;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import com.example.ordereasy.data.enums.EstadoOrden;
import com.example.ordereasy.data.enums.EstadoVisita;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.ErrorNegocioException;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class ReglasVisitaTest {

    @Test
    public void sinOrdenesOSoloRecibidasQuedaCancelada() {
        assertEquals(EstadoVisita.CANCELADA, ReglasVisita.estadoAlTerminar(Collections.emptyList()));
        assertEquals(EstadoVisita.CANCELADA, ReglasVisita.estadoAlTerminar(
                Arrays.asList(EstadoOrden.RECIBIDA, EstadoOrden.RECIBIDA)));
    }

    @Test
    public void conAlgunaEntregadaQuedaCerrada() {
        assertEquals(EstadoVisita.CERRADA, ReglasVisita.estadoAlTerminar(
                Arrays.asList(EstadoOrden.ENTREGADA, EstadoOrden.RECIBIDA)));
        assertEquals(EstadoVisita.CERRADA, ReglasVisita.estadoAlTerminar(
                Collections.singletonList(EstadoOrden.ENTREGADA)));
    }

    @Test
    public void noSePuedeTerminarConOrdenesEnPreparacionOListas() {
        for (EstadoOrden bloqueante : Arrays.asList(EstadoOrden.COCINANDO, EstadoOrden.LISTA)) {
            try {
                ReglasVisita.estadoAlTerminar(Arrays.asList(EstadoOrden.ENTREGADA, bloqueante));
                fail("Debía rechazar con " + bloqueante);
            } catch (ErrorNegocioException e) {
                assertEquals(ErrorApp.VISITA_NO_TERMINABLE, e.getError());
            }
        }
    }
}
