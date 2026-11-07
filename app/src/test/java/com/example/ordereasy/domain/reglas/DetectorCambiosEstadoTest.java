package com.example.ordereasy.domain.reglas;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.ordereasy.data.enums.EstadoOrden;
import com.example.ordereasy.data.model.Orden;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class DetectorCambiosEstadoTest {

    private static Orden orden(String id, long numero, EstadoOrden estado, Integer minutos) {
        Orden o = new Orden();
        o.setId(id);
        o.setNumero(numero);
        o.setEstado(estado);
        o.setMinutosEstimados(minutos);
        return o;
    }

    @Test
    public void laPrimeraCargaNoGeneraAvisos() {
        DetectorCambiosEstado detector = new DetectorCambiosEstado();
        assertTrue(detector.procesar(Collections.singletonList(orden("a", 128, EstadoOrden.LISTA, 15))).isEmpty());
    }

    @Test
    public void avisaAlPasarACocinandoYALista() {
        DetectorCambiosEstado detector = new DetectorCambiosEstado();
        detector.procesar(Collections.singletonList(orden("a", 128, EstadoOrden.RECIBIDA, null)));

        List<DetectorCambiosEstado.Aviso> avisos =
                detector.procesar(Collections.singletonList(orden("a", 128, EstadoOrden.COCINANDO, 15)));
        assertEquals(1, avisos.size());
        assertEquals(EstadoOrden.COCINANDO, avisos.get(0).getEstado());
        assertEquals("Tu orden #128 se está preparando (unos 15 min)", avisos.get(0).getMensaje());

        avisos = detector.procesar(Collections.singletonList(orden("a", 128, EstadoOrden.LISTA, 15)));
        assertEquals(1, avisos.size());
        assertEquals("¡Tu orden #128 está lista! El mesero la llevará pronto", avisos.get(0).getMensaje());
    }

    @Test
    public void noAvisaSiNoCambiaElEstadoNiPorOrdenesNuevasOEntregadas() {
        DetectorCambiosEstado detector = new DetectorCambiosEstado();
        detector.procesar(Collections.singletonList(orden("a", 128, EstadoOrden.LISTA, 15)));
        // Misma orden sin cambios + una orden nueva
        assertTrue(detector.procesar(Arrays.asList(
                orden("a", 128, EstadoOrden.LISTA, 15), orden("b", 129, EstadoOrden.RECIBIDA, null))).isEmpty());
        // Pasa a ENTREGADA: no es un aviso para el cliente
        assertTrue(detector.procesar(Arrays.asList(
                orden("a", 128, EstadoOrden.ENTREGADA, 15), orden("b", 129, EstadoOrden.RECIBIDA, null))).isEmpty());
    }
}
