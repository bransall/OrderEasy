package com.example.ordereasy.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class ContenidoQrTest {

    private static void esperarMesa(int numero, String codigo, String texto) {
        ContenidoQr.DatosMesa datos = ContenidoQr.parsear(texto);
        if (datos == null) {
            throw new AssertionError("No reconoció: " + texto);
        }
        assertEquals(numero, datos.getNumero());
        assertEquals(codigo, datos.getCodigo());
    }

    @Test
    public void generaYLeeElMismoContenido() {
        String qr = ContenidoQr.generar(7, "K7P2Q");
        assertEquals("easyorder://mesa?n=7&c=K7P2Q", qr);
        esperarMesa(7, "K7P2Q", qr);
    }

    @Test
    public void aceptaElFormatoAnteriorYMinusculas() {
        esperarMesa(1, "K7P2Q", "ordereasy://mesa?n=1&c=K7P2Q");
        esperarMesa(12, "K7P2Q", "  EasyOrder://mesa?n=12&c=k7p2q ");
    }

    @Test
    public void aceptaLoQueAgreganLosGeneradoresDeQr() {
        esperarMesa(1, "K7P2Q", "https://easyorder://mesa?n=1&c=K7P2Q");
        esperarMesa(1, "K7P2Q", "http://ordereasy://mesa?n=1&amp;c=K7P2Q");
        esperarMesa(1, "K7P2Q", "easyorder%3A%2F%2Fmesa%3Fn%3D1%26c%3DK7P2Q");
        esperarMesa(1, "K7P2Q", "easyorder://mesa?c=K7P2Q&n=1");
        esperarMesa(3, "ABCDE", "easyorder://mesa?n=3&c=ABCDE&utm_source=qr");
    }

    @Test
    public void rechazaQrAjenosOMalFormados() {
        assertNull(ContenidoQr.parsear(null));
        assertNull(ContenidoQr.parsear("https://www.google.com"));
        assertNull(ContenidoQr.parsear("easyorder://mesa?n=0&c=K7P2Q"));
        assertNull(ContenidoQr.parsear("easyorder://mesa?n=7&c=K0P2Q"));
        assertNull(ContenidoQr.parsear("easyorder://mesa?n=7"));
        assertNull(ContenidoQr.parsear("easyorder://mesa?nn=7&cc=K7P2Q"));
    }
}
