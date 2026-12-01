package com.example.ordereasy.domain.usecase.personal;

import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.data.model.Usuario;
import com.example.ordereasy.data.repository.AuthRepository;
import com.example.ordereasy.data.repository.UsuarioRepository;
import com.example.ordereasy.session.SesionPersonal;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

/**
 * Acceso del personal: chip de rol (Cocina / Mesero / Administración) + usuario + contraseña.
 *
 * Pasos:
 * 1. Inicia sesión en Firebase Auth con el usuario convertido en correo interno.
 * 2. Lee el perfil en usuarios/{uid}.
 * 3. Rechaza si no hay perfil, si está desactivado o si su rol no puede entrar al módulo elegido.
 *    En esos casos cierra la sesión de Firebase para no dejarla abierta a medias.
 * 4. Guarda en el teléfono el módulo y el nombre ("Hola, Administrador").
 */
public class IniciarSesion {

    private final AuthRepository auth;
    private final UsuarioRepository usuarios;
    private final SesionPersonal sesion;

    public IniciarSesion(AuthRepository auth, UsuarioRepository usuarios, SesionPersonal sesion) {
        this.auth = auth;
        this.usuarios = usuarios;
        this.sesion = sesion;
    }

    public void ejecutar(Rol modulo, String usuario, String password, ResultadoCallback<Usuario> callback) {
        if (modulo == null) {
            callback.alCompletar(Resultado.error(ErrorApp.DATOS_INVALIDOS));
            return;
        }
        sesion.limpiar();
        auth.iniciarSesionPersonal(usuario, password, login -> {
            if (!login.esExito()) {
                callback.alCompletar(Resultado.error(login.getError()));
                return;
            }
            String uid = login.getDato();
            usuarios.obtener(uid, perfil -> {
                ErrorApp error = validarPerfil(perfil, modulo);
                if (error != null) {
                    auth.cerrarSesion();
                    callback.alCompletar(Resultado.error(error));
                    return;
                }
                Usuario u = perfil.getDato();
                sesion.guardar(uid, u.getNombre(), modulo);
                callback.alCompletar(Resultado.exito(u));
            });
        });
    }

    /** Devuelve el error que impide entrar, o null si puede entrar. También lo usa RestaurarSesion. */
    static ErrorApp validarPerfil(Resultado<Usuario> perfil, Rol modulo) {
        if (!perfil.esExito()) {
            // Sin permiso para leer su perfil = la cuenta existe pero no tiene perfil válido.
            return perfil.getError() == ErrorApp.SIN_PERMISO ? ErrorApp.PERFIL_NO_ENCONTRADO : perfil.getError();
        }
        Usuario u = perfil.getDato();
        if (u == null || u.getRol() == null) {
            return ErrorApp.PERFIL_NO_ENCONTRADO;
        }
        if (!u.isActivo()) {
            return u.isPendiente() ? ErrorApp.CUENTA_PENDIENTE : ErrorApp.USUARIO_INACTIVO;
        }
        if (!u.getRol().puedeOperarComo(modulo)) {
            return ErrorApp.ROL_INCORRECTO;
        }
        return null;
    }
}
