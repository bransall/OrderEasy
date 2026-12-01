package com.example.ordereasy.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

public class FormatoTest {

    private static final long MINUTO = 60_000L;

    private static Date fecha(int anio, int mes, int dia, int hora, int minuto) {
        Calendar c = Zona.calendario();
        c.clear();
        c.set(anio, mes - 1, dia, hora, minuto, 0);
        return c.getTime();
    }

    @Test
    public void precioEnDolares() {
        assertEquals("$6.25", Formato.precio(625));
        assertEquals("$0.50", Formato.precio(50));
        assertEquals("$142.50", Formato.precio(14250));
    }

    @Test
    public void parsearPrecioValido() {
        assertEquals(Long.valueOf(625), Formato.parsearPrecio("$6.25"));
        assertEquals(Long.valueOf(625), Formato.parsearPrecio("6,25"));
        assertEquals(Long.valueOf(600), Formato.parsearPrecio(" 6 "));
        assertEquals(Long.valueOf(650), Formato.parsearPrecio("6.5"));
        assertEquals(Long.valueOf(625), Formato.parsearPrecio("6.250"));
    }

    @Test
    public void parsearPrecioInvalido() {
        assertNull(Formato.parsearPrecio(null));
        assertNull(Formato.parsearPrecio(""));
        assertNull(Formato.parsearPrecio("abc"));
        assertNull(Formato.parsearPrecio("0"));
        assertNull(Formato.parsearPrecio("-3"));
        assertNull(Formato.parsearPrecio("6.255"));
    }

    @Test
    public void contadoresDeCocinaYMesero() {
        assertEquals("1 pedido pendiente", Formato.pedidosPendientes(1));
        assertEquals("4 pedidos pendientes", Formato.pedidosPendientes(4));
        assertEquals("0 pedidos pendientes", Formato.pedidosPendientes(0));
        assertEquals("1 pedido por entregar", Formato.pedidosPorEntregar(1));
        assertEquals("2 pedidos por entregar", Formato.pedidosPorEntregar(2));
    }

    @Test
    public void numeroDeOrden() {
        assertEquals("#128", Formato.numeroOrden(128));
    }

    @Test
    public void horaEnFormatoDoceHoras() {
        assertEquals("12:40 pm", Formato.hora(fecha(2026, 10, 26, 12, 40)));
        assertEquals("11:05 am", Formato.hora(fecha(2026, 10, 26, 11, 5)));
        assertEquals("12:00 am", Formato.hora(fecha(2026, 10, 26, 0, 0)));
    }

    @Test
    public void laHoraEsLaDelRestauranteAunqueElTelefonoTengaOtraZona() {
        // 11 de noviembre de 2026, 05:59 en UTC = 10 de noviembre, 11:59 pm en El Salvador.
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utc.clear();
        utc.set(2026, Calendar.NOVEMBER, 11, 5, 59, 0);
        TimeZone delTelefono = TimeZone.getDefault();
        try {
            for (String zona : new String[]{"UTC", "America/Los_Angeles", "Asia/Tokyo"}) {
                TimeZone.setDefault(TimeZone.getTimeZone(zona));
                assertEquals("11:59 pm", Formato.hora(utc.getTime()));
            }
        } finally {
            TimeZone.setDefault(delTelefono);
        }
        assertEquals("7:40 pm", Formato.hora(fecha(2026, 10, 26, 19, 40)));
    }

    @Test
    public void fechaDelHistorial() {
        long ahora = fecha(2026, 10, 26, 15, 0).getTime();
        assertEquals("Hoy, 11:20 am", Formato.fechaHistorial(fecha(2026, 10, 26, 11, 20), ahora));
        assertEquals("Ayer, 7:40 pm", Formato.fechaHistorial(fecha(2026, 10, 25, 19, 40), ahora));
        assertEquals("12/10, 7:40 pm", Formato.fechaHistorial(fecha(2026, 10, 12, 19, 40), ahora));
        // Pasada la medianoche sigue siendo la jornada de la noche anterior...
        assertEquals("Hoy, 12:30 am", Formato.fechaHistorial(fecha(2026, 10, 27, 0, 30),
                fecha(2026, 10, 27, 1, 0).getTime()));
        // ...y en la tarde siguiente ya es "Ayer".
        assertEquals("Ayer, 12:30 am", Formato.fechaHistorial(fecha(2026, 10, 27, 0, 30),
                fecha(2026, 10, 27, 22, 0).getTime()));
    }

    @Test
    public void tiempoTranscurrido() {
        Date lista = new Date(1_000_000L);
        assertEquals("hace un momento", Formato.haceMinutos(lista, 1_000_000L + 30_000L));
        assertEquals("hace 3 min", Formato.haceMinutos(lista, 1_000_000L + 3 * MINUTO + 10_000L));
    }

    @Test
    public void tiempoRestanteDeCocina() {
        Date inicio = new Date(1_000_000L);
        assertEquals(10, Formato.minutosRestantes(inicio, 15, 1_000_000L + 5 * MINUTO));
        assertEquals(1, Formato.minutosRestantes(inicio, 15, 1_000_000L + 14 * MINUTO + 30_000L));
        assertEquals(0, Formato.minutosRestantes(inicio, 15, 1_000_000L + 20 * MINUTO));
        assertEquals("Listo en ~10 min", Formato.textoTiempoRestante(inicio, 15, 1_000_000L + 5 * MINUTO));
    }

    @Test
    public void cocinaVeElAtraso() {
        Date inicio = new Date(1_000_000L);
        assertEquals("Tiempo cumplido", Formato.textoTiempoRestante(inicio, 15, 1_000_000L + 15 * MINUTO + 20_000L));
        assertEquals("Atrasada +5 min", Formato.textoTiempoRestante(inicio, 15, 1_000_000L + 20 * MINUTO));
        assertEquals(5, Formato.minutosDeAtraso(inicio, 15, 1_000_000L + 20 * MINUTO + 30_000L));
        assertEquals(0, Formato.minutosDeAtraso(inicio, 15, 1_000_000L + 10 * MINUTO));
    }

    @Test
    public void clienteVeUnMensajeTranquiloSiSeAtrasa() {
        Date inicio = new Date(1_000_000L);
        assertEquals("Listo en ~10 min", Formato.textoTiempoParaCliente(inicio, 15, 1_000_000L + 5 * MINUTO));
        assertEquals("Está tomando un poco más de lo previsto",
                Formato.textoTiempoParaCliente(inicio, 15, 1_000_000L + 20 * MINUTO));
    }
}
