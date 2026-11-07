package com.example.ordereasy.util;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * El personal inicia sesión con un nombre de usuario ("cocina01"), pero Firebase Auth trabaja
 * con correos. Esta clase convierte uno en otro: "cocina01" → "cocina01@ordereasy.app".
 */
public final class Credenciales {

    /** De 3 a 30 caracteres: letras minúsculas, números, punto, guion y guion bajo. */
    private static final Pattern PATRON_USUARIO = Pattern.compile("^[a-z0-9._-]{3,30}$");

    private Credenciales() {
    }

    /** Quita espacios y pasa a minúsculas. */
    public static String normalizarUsuario(String usuario) {
        if (usuario == null) {
            return "";
        }
        return usuario.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean esUsuarioValido(String usuario) {
        return PATRON_USUARIO.matcher(normalizarUsuario(usuario)).matches();
    }

    public static boolean esPasswordValida(String password) {
        return password != null && password.length() >= Constantes.MIN_LONGITUD_PASSWORD;
    }

    /**
     * Convierte el usuario en el correo interno de Firebase Auth.
     *
     * @throws IllegalArgumentException si el usuario no es válido
     */
    public static String usuarioACorreo(String usuario) {
        if (!esUsuarioValido(usuario)) {
            throw new IllegalArgumentException("Usuario no válido: " + usuario);
        }
        return normalizarUsuario(usuario) + "@" + Constantes.DOMINIO_CORREO_INTERNO;
    }
}
