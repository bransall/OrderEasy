package com.example.ordereasy.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class ContenidoQrTest {

    @Test
    public void generaYLeeElMismoContenido() {
        String qr = ContenidoQr.generar(7, "K7P2Q");
        assertEquals("ordereasy://mesa?n=7&c=K7P2Q", qr);
        ContenidoQr.DatosMesa datos = ContenidoQr.parsear(qr);
        assertEquals(7, datos.getNumero());
        assertEquals("K7P2Q", datos.getCodigo());
    }

    @Test
    public void aceptaCodigoEnMinusculasYEspaciosAlrededor() {
        assertEquals("K7P2Q", ContenidoQr.parsear("  ordereasy://mesa?n=12&c=k7p2q ").getCodigo());
    }

    @Test
    public void rechazaQrAjenosOMalFormados() {
        assertNull(ContenidoQr.parsear(null));
        assertNull(ContenidoQr.parsear("https://www.google.com"));
        assertNull(ContenidoQr.parsear("ordereasy://mesa?n=0&c=K7P2Q"));
        assertNull(ContenidoQr.parsear("ordereasy://mesa?n=7&c=K0P2Q"));
        assertNull(ContenidoQr.parsear("ordereasy://mesa?n=7"));
    }
}
