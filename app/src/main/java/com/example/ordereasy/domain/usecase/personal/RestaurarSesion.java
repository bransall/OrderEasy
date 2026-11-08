package com.example.ordereasy.domain.usecase.personal;

import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.data.repository.AuthRepository;
import com.example.ordereasy.data.repository.UsuarioRepository;
import com.example.ordereasy.session.SesionPersonal;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

/**
 * Al abrir la app: si un empleado dejó la sesión abierta, lo devuelve a su módulo sin pedir la
 * contraseña otra vez. Antes vuelve a leer su perfil, por si el admin lo desactivó o le cambió el rol.
 */
public class RestaurarSesion {

    private final AuthRepository auth;
    private final UsuarioRepository usuarios;
    private final SesionPersonal sesion;

    public RestaurarSesion(AuthRepository auth, UsuarioRepository usuarios, SesionPersonal sesion) {
        this.auth = auth;
        this.usuarios = usuarios;
        this.sesion = sesion;
    }

    /** True si hay una sesión de personal guardada que vale la pena revisar. */
    public boolean haySesionGuardada() {
        String uid = auth.uidActual();
        return sesion.haySesion() && uid != null && !auth.esClienteAnonimo() && uid.equals(sesion.getUid());
    }

    /** Devuelve el módulo al que debe ir, o un error (y en ese caso la sesión queda cerrada). */
    public void ejecutar(ResultadoCallback<Rol> callback) {
        if (!haySesionGuardada()) {
            sesion.limpiar();
            callback.alCompletar(Resultado.error(ErrorApp.SESION_EXPIRADA));
            return;
        }
        Rol modulo = sesion.getRol();
        usuarios.obtener(sesion.getUid(), perfil -> {
            if (!perfil.esExito() && perfil.getError() == ErrorApp.SIN_CONEXION) {
                // Sin internet no se puede revisar: se respeta la sesión; las reglas del servidor
                // seguirán bloqueando cualquier escritura si el usuario fue desactivado.
                callback.alCompletar(Resultado.exito(modulo));
                return;
            }
            ErrorApp error = IniciarSesion.validarPerfil(perfil, modulo);
            if (error != null) {
                auth.cerrarSesion();
                sesion.limpiar();
                callback.alCompletar(Resultado.error(error));
                return;
            }
            callback.alCompletar(Resultado.exito(modulo));
        });
    }
}
