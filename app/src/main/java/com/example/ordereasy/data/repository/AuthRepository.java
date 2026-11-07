package com.example.ordereasy.data.repository;

import com.example.ordereasy.data.remote.AuthRemote;
import com.example.ordereasy.util.Credenciales;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;
import com.google.firebase.auth.FirebaseUser;

/** Sesiones en Firebase Auth: cliente anónimo y personal con usuario y contraseña. */
public class AuthRepository {

    private final AuthRemote remote;

    public AuthRepository(AuthRemote remote) {
        this.remote = remote;
    }

    /** UID de quien tiene la sesión abierta, o null. */
    public String uidActual() {
        FirebaseUser usuario = remote.usuarioActual();
        return usuario == null ? null : usuario.getUid();
    }

    public boolean esClienteAnonimo() {
        FirebaseUser usuario = remote.usuarioActual();
        return usuario != null && usuario.isAnonymous();
    }

    /**
     * Garantiza una sesión anónima para el cliente y devuelve su uid.
     * Si ya hay una sesión anónima en este teléfono, se reutiliza (así el cliente conserva su visita).
     * Si había un empleado conectado, se cierra su sesión primero.
     */
    public void iniciarComoCliente(ResultadoCallback<String> callback) {
        FirebaseUser actual = remote.usuarioActual();
        if (actual != null && actual.isAnonymous()) {
            callback.alCompletar(Resultado.exito(actual.getUid()));
            return;
        }
        if (actual != null) {
            remote.cerrarSesion();
        }
        Tareas.entregar(remote.iniciarAnonimo(), r -> r.getUser().getUid(), callback);
    }

    /** Inicia sesión del personal con su nombre de usuario ("cocina01") y devuelve su uid. */
    public void iniciarSesionPersonal(String usuario, String password, ResultadoCallback<String> callback) {
        if (!Credenciales.esUsuarioValido(usuario) || password == null || password.isEmpty()) {
            callback.alCompletar(Resultado.error(ErrorApp.CREDENCIALES_INVALIDAS));
            return;
        }
        String correo = Credenciales.usuarioACorreo(usuario);
        Tareas.entregar(remote.iniciarConCorreo(correo, password), r -> r.getUser().getUid(), callback);
    }

    /** Crea la cuenta de un empleado sin cerrar la sesión del admin. Devuelve el uid nuevo. */
    public void crearCuentaPersonal(String usuario, String password, ResultadoCallback<String> callback) {
        if (!Credenciales.esUsuarioValido(usuario) || !Credenciales.esPasswordValida(password)) {
            callback.alCompletar(Resultado.error(ErrorApp.DATOS_INVALIDOS));
            return;
        }
        Tareas.entregar(remote.crearCuenta(Credenciales.usuarioACorreo(usuario), password), callback);
    }

    public void cerrarSesion() {
        remote.cerrarSesion();
    }
}
