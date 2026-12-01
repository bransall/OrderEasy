package com.example.ordereasy.domain.usecase.admin;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.data.model.Usuario;
import com.example.ordereasy.data.repository.AuthRepository;
import com.example.ordereasy.data.repository.UsuarioRepository;
import com.example.ordereasy.domain.reglas.ValidacionAdmin;
import com.example.ordereasy.domain.usecase.personal.SesionDePersonal;
import com.example.ordereasy.util.Credenciales;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

import java.util.List;

/**
 * Usuarios y roles + Formulario de usuario. Las escrituras van por la API REST (UsuarioDao), que usa
 * el SDK de administrador de Firebase: puede crear y borrar cuentas sin cerrar la sesión del admin.
 * También aprueba las cuentas que el personal creó desde "Crear cuenta" (quedan pendientes).
 */
public class GestionarUsuarios {

    private final AuthRepository auth;
    private final UsuarioRepository usuarios;
    private final SesionDePersonal sesion;

    public GestionarUsuarios(AuthRepository auth, UsuarioRepository usuarios, SesionDePersonal sesion) {
        this.auth = auth;
        this.usuarios = usuarios;
        this.sesion = sesion;
    }

    /** Lista del personal en tiempo real, con iniciales, rol y si está activo. */
    public LiveData<Resultado<List<Usuario>>> usuarios() {
        return usuarios.escucharTodos();
    }

    /**
     * "Guardar usuario": valida en el teléfono y la API crea la cuenta de Firebase Auth y su perfil
     * (revisa que el nombre de usuario no exista). El admin no pierde su sesión.
     */
    public void crear(FormularioUsuario form, ResultadoCallback<Usuario> callback) {
        if (SoloAdmin.uidOAvisar(sesion, callback) == null
                || !SoloAdmin.validar(() -> ValidacionAdmin.validarUsuario(
                        form.nombreCompleto, form.usuario, form.password, form.rol), callback)) {
            return;
        }
        usuarios.crear(form.nombreCompleto.trim(), Credenciales.normalizarUsuario(form.usuario),
                form.password, form.rol, callback);
    }

    /** Editar nombre y rol. El usuario y la contraseña no se cambian desde aquí. */
    public void actualizar(String uid, String nombreCompleto, Rol rol, ResultadoCallback<Void> callback) {
        String adminUid = SoloAdmin.uidOAvisar(sesion, callback);
        if (adminUid == null
                || !SoloAdmin.validar(() -> {
                    ValidacionAdmin.validarUsuario(nombreCompleto, null, null, rol);
                    ValidacionAdmin.validarCambioSobreSiMismo(adminUid, uid, rol, null);
                }, callback)) {
            return;
        }
        usuarios.actualizarDatos(uid, nombreCompleto.trim(), rol, callback);
    }

    /** Activar / desactivar. Un usuario desactivado ya no puede iniciar sesión ni usar la app. */
    public void cambiarActivo(String uid, boolean activo, ResultadoCallback<Void> callback) {
        String adminUid = SoloAdmin.uidOAvisar(sesion, callback);
        if (adminUid == null
                || !SoloAdmin.validar(() -> ValidacionAdmin.validarCambioSobreSiMismo(adminUid, uid, null, activo),
                        callback)) {
            return;
        }
        usuarios.cambiarActivo(uid, activo, callback);
    }

    /** Elimina la cuenta y el perfil del empleado (no se puede eliminar a uno mismo). */
    public void eliminar(String uid, ResultadoCallback<Void> callback) {
        String adminUid = SoloAdmin.uidOAvisar(sesion, callback);
        if (adminUid == null) {
            return;
        }
        if (adminUid.equals(uid)) {
            callback.alCompletar(Resultado.error(ErrorApp.NO_PUEDE_MODIFICARSE));
            return;
        }
        usuarios.eliminar(uid, callback);
    }
}
