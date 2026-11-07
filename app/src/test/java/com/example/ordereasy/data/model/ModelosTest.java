package com.example.ordereasy.data.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.ordereasy.data.enums.EstadoMesa;
import com.example.ordereasy.data.enums.Rol;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class ModelosTest {

    private static final long MINUTO = 60_000L;

    @Test
    public void itemOrdenCalculaSubtotal() {
        ItemOrden item = new ItemOrden("p1", "Pupusas revueltas (3)", 350, 2);
        assertEquals(700, item.getSubtotalCentavos());
    }

    @Test
    public void ordenCalculaTotalYResumen() {
        List<ItemOrden> items = Arrays.asList(
                new ItemOrden("p1", "Casamiento con carne asada", 625, 1),
                new ItemOrden("p2", "Pupusas revueltas (3)", 700, 2),
                new ItemOrden("p3", "Horchata", 300, 2));
        assertEquals(2625, Orden.calcularTotal(items));

        Orden orden = new Orden();
        orden.setItems(items);
        assertEquals("1x Casamiento con carne asada, 2x Pupusas revueltas (3), 2x Horchata",
                orden.resumenItems());
    }

    @Test
    public void mesaSinPedidosSeAbandonaALos15Minutos() {
        long entrada = 1_000_000L;
        assertFalse(Mesa.estaAbandonada(EstadoMesa.OCUPADA, false, entrada, entrada + 14 * MINUTO));
        assertTrue(Mesa.estaAbandonada(EstadoMesa.OCUPADA, false, entrada, entrada + 15 * MINUTO));
    }

    @Test
    public void mesaConPedidosOLibreNoSeConsideraAbandonada() {
        long entrada = 1_000_000L;
        long tarde = entrada + 60 * MINUTO;
        assertFalse(Mesa.estaAbandonada(EstadoMesa.OCUPADA, true, entrada, tarde));
        assertFalse(Mesa.estaAbandonada(EstadoMesa.LIBRE, false, entrada, tarde));
        assertFalse(Mesa.estaAbandonada(EstadoMesa.OCUPADA, false, null, tarde));
    }

    @Test
    public void inicialesDelUsuario() {
        assertEquals("ML", new Usuario("María López", "mlopez", Rol.COCINA).obtenerIniciales());
        assertEquals("CR", new Usuario("Carlos Andrés Ramírez", "cramirez", Rol.ADMIN).obtenerIniciales());
        assertEquals("A", new Usuario("ana", "ana", Rol.MESERO).obtenerIniciales());
    }
}
