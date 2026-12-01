package com.example.ordereasy.data.dao;

import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.data.model.Usuario;
import com.example.ordereasy.util.ResultadoCallback;

/**
 * Patrón DAO: cuentas del personal. La API crea la cuenta de Firebase Authentication y el perfil
 * a la vez (con el SDK de administrador), así que el admin no pierde su sesión en el teléfono.
 */
public interface UsuarioDao {

    /** Lo hace el admin: el usuario queda activo. */
    void crear(String nombre, String usuario, String password, Rol rol, ResultadoCallback<Usuario> callback);

    /** Lo hace el propio empleado desde "Crear cuenta": queda pendiente hasta que el admin lo apruebe. */
    void registrar(String nombre, String usuario, String password, Rol rol, ResultadoCallback<Usuario> callback);

    void actualizar(String uid, String nombre, Rol rol, ResultadoCallback<Void> callback);

    /** Activar también aprueba una cuenta pendiente. */
    void cambiarActivo(String uid, boolean activo, ResultadoCallback<Void> callback);

    /** Borra la cuenta de Authentication y el perfil. */
    void eliminar(String uid, ResultadoCallback<Void> callback);
}
