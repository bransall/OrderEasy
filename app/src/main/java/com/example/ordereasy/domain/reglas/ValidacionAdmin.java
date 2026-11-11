package com.example.ordereasy.domain.reglas;

import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.util.Constantes;
import com.example.ordereasy.util.Credenciales;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.ErrorNegocioException;
import com.example.ordereasy.util.Formato;

/**
 * Validaciones de los formularios del admin. El detalle del error dice qué campo revisar,
 * por ejemplo "Revisa los datos ingresados: Precio".
 */
public final class ValidacionAdmin {

    private ValidacionAdmin() {
    }

    /**
     * Formulario de producto.
     *
     * @return el precio en centavos
     */
    public static long validarProducto(String nombre, String descripcion, String precioTexto, String categoriaId) {
        if (vacio(nombre) || nombre.trim().length() > Constantes.MAX_LONGITUD_NOMBRE) {
            throw invalido("Nombre del producto");
        }
        if (descripcion != null && descripcion.trim().length() > Constantes.MAX_LONGITUD_DESCRIPCION) {
            throw invalido("Descripción (máximo " + Constantes.MAX_LONGITUD_DESCRIPCION + " caracteres)");
        }
        Long precio = Formato.parsearPrecio(precioTexto);
        if (precio == null) {
            throw invalido("Precio");
        }
        if (vacio(categoriaId)) {
            throw invalido("Categoría");
        }
        return precio;
    }

    /** Número de mesa del 1 al {@link Constantes#MAX_NUMERO_MESA}. */
    public static void validarNumeroMesa(int numero) {
        if (numero < 1 || numero > Constantes.MAX_NUMERO_MESA) {
            throw invalido("Número de mesa (1 a " + Constantes.MAX_NUMERO_MESA + ")");
        }
    }

    /**
     * Formulario de usuario.
     *
     * @param password null al editar (la contraseña no se cambia desde ahí)
     */
    public static void validarUsuario(String nombre, String usuario, String password, Rol rol) {
        if (vacio(nombre) || nombre.trim().length() > Constantes.MAX_LONGITUD_NOMBRE) {
            throw invalido("Nombre completo");
        }
        if (usuario != null && !Credenciales.esUsuarioValido(usuario)) {
            throw invalido("Usuario (3 a 30 letras minúsculas, números, punto o guion)");
        }
        if (password != null && !Credenciales.esPasswordValida(password)) {
            throw invalido("Contraseña (mínimo " + Constantes.MIN_LONGITUD_PASSWORD + " caracteres)");
        }
        if (rol == null) {
            throw invalido("Rol");
        }
    }

    /**
     * El admin no puede quitarse el rol de administrador ni desactivarse: se quedaría sin acceso
     * y, si es el único, nadie podría administrar la app.
     *
     * @param nuevoRol rol que se quiere asignar, o null si no cambia
     * @param activo   nuevo estado, o null si no cambia
     */
    public static void validarCambioSobreSiMismo(String adminUid, String uidObjetivo, Rol nuevoRol, Boolean activo) {
        if (adminUid == null || !adminUid.equals(uidObjetivo)) {
            return;
        }
        if ((nuevoRol != null && nuevoRol != Rol.ADMIN) || Boolean.FALSE.equals(activo)) {
            throw new ErrorNegocioException(ErrorApp.NO_PUEDE_MODIFICARSE);
        }
    }

    private static boolean vacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    /** Nombre del restaurante: de 2 a 60 caracteres sin contar espacios al inicio y al final. */
    public static void validarNombreRestaurante(String nombre) {
        int largo = nombre == null ? 0 : nombre.trim().length();
        if (largo < Constantes.MIN_LONGITUD_NOMBRE_RESTAURANTE || largo > Constantes.MAX_LONGITUD_NOMBRE_RESTAURANTE) {
            throw invalido("Nombre del restaurante (" + Constantes.MIN_LONGITUD_NOMBRE_RESTAURANTE + " a "
                    + Constantes.MAX_LONGITUD_NOMBRE_RESTAURANTE + " caracteres)");
        }
    }

    private static ErrorNegocioException invalido(String campo) {
        return new ErrorNegocioException(ErrorApp.DATOS_INVALIDOS, campo);
    }
}
