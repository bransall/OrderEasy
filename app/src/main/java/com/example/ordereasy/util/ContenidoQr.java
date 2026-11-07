package com.example.ordereasy.util;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Texto que lleva el QR de cada mesa: {@code ordereasy://mesa?n=7&c=K7P2Q}.
 * El admin lo genera; el cliente lo escanea y de ahí salen el número y el código de la mesa.
 */
public final class ContenidoQr {

    private static final String PREFIJO = "ordereasy://mesa";
    private static final Pattern PATRON = Pattern.compile(
            "^ordereasy://mesa\\?n=(\\d{1,4})&c=([A-Za-z0-9]+)$");

    private ContenidoQr() {
    }

    public static String generar(int numeroMesa, String codigo) {
        return PREFIJO + "?n=" + numeroMesa + "&c=" + codigo;
    }

    /** Devuelve los datos de la mesa, o null si el texto no es un QR de OrderEasy. */
    public static DatosMesa parsear(String texto) {
        if (texto == null) {
            return null;
        }
        Matcher m = PATRON.matcher(texto.trim());
        if (!m.matches()) {
            return null;
        }
        int numero = Integer.parseInt(m.group(1));
        String codigo = m.group(2).toUpperCase(Locale.ROOT);
        if (numero <= 0 || !GeneradorCodigo.esFormatoValido(codigo)) {
            return null;
        }
        return new DatosMesa(numero, codigo);
    }

    /** Número y código leídos de un QR. */
    public static final class DatosMesa {
        private final int numero;
        private final String codigo;

        public DatosMesa(int numero, String codigo) {
            this.numero = numero;
            this.codigo = codigo;
        }

        public int getNumero() {
            return numero;
        }

        public String getCodigo() {
            return codigo;
        }
    }
}
