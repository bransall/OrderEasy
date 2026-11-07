package com.example.ordereasy.domain.reglas;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.ordereasy.data.enums.EstadoMesa;
import com.example.ordereasy.data.model.Mesa;
import com.google.firebase.Timestamp;

import org.junit.Test;

import java.util.Date;

public class ReglasMesaTest {

    private static final long MINUTO = 60_000L;
    private static final long AHORA = 100 * MINUTO;

    private static Mesa ocupada(long ocupadaDesde, boolean tienePedidos) {
        Mesa mesa = new Mesa(4);
        mesa.setEstado(EstadoMesa.OCUPADA);
        mesa.setVisitaActivaId("v1");
        mesa.setOcupadaDesde(new Timestamp(new Date(ocupadaDesde)));
        mesa.setTienePedidos(tienePedidos);
        return mesa;
    }

    @Test
    public void mesaInexistenteOLibre() {
        assertEquals(DisponibilidadMesa.NO_EXISTE, ReglasMesa.evaluar(null, AHORA));
        assertEquals(DisponibilidadMesa.DISPONIBLE, ReglasMesa.evaluar(new Mesa(7), AHORA));
    }

    @Test
    public void mesaOcupadaRecienteNoSePuedeTomar() {
        assertEquals(DisponibilidadMesa.OCUPADA, ReglasMesa.evaluar(ocupada(AHORA - 5 * MINUTO, false), AHORA));
    }

    @Test
    public void mesaSinPedidosDe15MinutosEstaAbandonada() {
        assertEquals(DisponibilidadMesa.ABANDONADA, ReglasMesa.evaluar(ocupada(AHORA - 15 * MINUTO, false), AHORA));
    }

    @Test
    public void mesaConPedidosNuncaSeAbandona() {
        assertEquals(DisponibilidadMesa.OCUPADA, ReglasMesa.evaluar(ocupada(AHORA - 90 * MINUTO, true), AHORA));
    }

    @Test
    public void soloDisponibleYAbandonadaSePuedenOcupar() {
        assertTrue(DisponibilidadMesa.DISPONIBLE.sePuedeOcupar());
        assertTrue(DisponibilidadMesa.ABANDONADA.sePuedeOcupar());
        assertFalse(DisponibilidadMesa.OCUPADA.sePuedeOcupar());
        assertFalse(DisponibilidadMesa.NO_EXISTE.sePuedeOcupar());
    }
}
