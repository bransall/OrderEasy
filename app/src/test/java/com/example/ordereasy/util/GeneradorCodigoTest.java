package com.example.ordereasy.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class GeneradorCodigoTest {

    @Test
    public void generaCodigosConLongitudYAlfabetoCorrectos() {
        for (int i = 0; i < 200; i++) {
            String codigo = GeneradorCodigo.generar();
            assertEquals(Constantes.LONGITUD_CODIGO_MESA, codigo.length());
            assertTrue(GeneradorCodigo.esFormatoValido(codigo));
        }
    }

    @Test
    public void normalizaLoQueEscribeElCliente() {
        assertEquals("K7P2Q", GeneradorCodigo.normalizar(" k7p 2q "));
        assertEquals("", GeneradorCodigo.normalizar(null));
    }

    @Test
    public void rechazaFormatosInvalidos() {
        assertFalse(GeneradorCodigo.esFormatoValido(null));
        assertFalse(GeneradorCodigo.esFormatoValido("K7P2"));     // corto
        assertFalse(GeneradorCodigo.esFormatoValido("K7P2QQ"));   // largo
        assertFalse(GeneradorCodigo.esFormatoValido("K0P2Q"));    // 0 no está en el alfabeto
        assertFalse(GeneradorCodigo.esFormatoValido("k7p2q"));    // sin normalizar
    }
}
