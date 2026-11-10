package com.example.ordereasy.util;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Texto que lleva el QR de cada mesa: {@code easyorder://mesa?n=7&c=K7P2Q}.
 * El admin lo genera; el cliente lo escanea y de ahí salen el número y el código de la mesa.
 *
 * La lectura es tolerante porque muchos generadores de QR modifican el texto: le agregan
 * "https://" delante, codifican los símbolos (%3A%2F…), cambian "&" por "&amp;" o invierten
 * el orden de los datos. También se acepta el formato anterior {@code ordereasy://}.
 */
public final class ContenidoQr {

    private static final String PREFIJO = "easyorder://mesa";
    /** Busca "easyorder://mesa?..." (u "ordereasy://mesa?...") en cualquier parte del texto. */
    private static final Pattern ESQUEMA = Pattern.compile("(?i)(?:easyorder|ordereasy)://mesa\\?(\\S*)");
    private static final Pattern NUMERO = Pattern.compile("(?:^|&)n=(\\d{1,4})(?=&|$)");
    private static final Pattern CODIGO = Pattern.compile("(?:^|&)c=([A-Za-z0-9]+)(?=&|$)");

    private ContenidoQr() {
    }

    public static String generar(int numeroMesa, String codigo) {
        return PREFIJO + "?n=" + numeroMesa + "&c=" + codigo;
    }

    /** Devuelve los datos de la mesa, o null si el texto no es un QR de una mesa de EasyOrder. */
    public static DatosMesa parsear(String texto) {
        if (texto == null) {
            return null;
        }
        DatosMesa datos = buscar(texto.trim());
        if (datos == null) {
            datos = buscar(decodificar(texto.trim()));
        }
        return datos;
    }

    private static DatosMesa buscar(String texto) {
        if (texto == null) {
            return null;
        }
        Matcher esquema = ESQUEMA.matcher(texto);
        if (!esquema.find()) {
            return null;
        }
        String datos = esquema.group(1).replace("&amp;", "&");
        Matcher n = NUMERO.matcher(datos);
        Matcher c = CODIGO.matcher(datos);
        if (!n.find() || !c.find()) {
            return null;
        }
        int numero = Integer.parseInt(n.group(1));
        String codigo = c.group(1).toUpperCase(Locale.ROOT);
        if (numero <= 0 || !GeneradorCodigo.esFormatoValido(codigo)) {
            return null;
        }
        return new DatosMesa(numero, codigo);
    }

    /** "easyorder%3A%2F%2Fmesa%3Fn%3D1..." → "easyorder://mesa?n=1..." (null si no se puede). */
    private static String decodificar(String texto) {
        try {
            return URLDecoder.decode(texto, "UTF-8");
        } catch (UnsupportedEncodingException | IllegalArgumentException e) {
            return null;
        }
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
