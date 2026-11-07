package com.example.ordereasy.util;

import java.security.SecureRandom;
import java.util.Locale;

/**
 * Genera y valida los códigos secretos de las mesas (ej. "K7P2Q").
 * El alfabeto excluye caracteres que se confunden al leerlos impresos: 0/O y 1/I.
 */
public final class GeneradorCodigo {

    static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private GeneradorCodigo() {
    }

    public static String generar() {
        return generar(Constantes.LONGITUD_CODIGO_MESA);
    }

    public static String generar(int longitud) {
        StringBuilder sb = new StringBuilder(longitud);
        for (int i = 0; i < longitud; i++) {
            sb.append(ALFABETO.charAt(RANDOM.nextInt(ALFABETO.length())));
        }
        return sb.toString();
    }

    /** Quita espacios y pasa a mayúsculas lo que escribió el cliente ("k7p 2q" → "K7P2Q"). */
    public static String normalizar(String codigo) {
        if (codigo == null) {
            return "";
        }
        return codigo.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
    }

    /** Indica si el texto (ya normalizado) tiene la forma de un código válido. */
    public static boolean esFormatoValido(String codigo) {
        if (codigo == null || codigo.length() != Constantes.LONGITUD_CODIGO_MESA) {
            return false;
        }
        for (int i = 0; i < codigo.length(); i++) {
            if (ALFABETO.indexOf(codigo.charAt(i)) < 0) {
                return false;
            }
        }
        return true;
    }
}
