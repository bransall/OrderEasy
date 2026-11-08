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
 * Usuarios y roles + Formulario de usuario.
 * Los usuarios no se borran: se desactivan (Firebase no permite borrar cuentas ajenas desde la app).
 * Si alguien olvida su contraseña, el admin lo desactiva y le crea un usuario nuevo.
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
     * "Guardar usuario": valida, revisa que el nombre de usuario no exista, crea la cuenta en
     * Firebase Auth (sin cerrar la sesión del admin) y guarda su perfil.
     */
    public void crear(FormularioUsuario form, ResultadoCallback<Usuario> callback) {
        if (SoloAdmin.uidOAvisar(sesion, callback) == null
                || !SoloAdmin.validar(() -> ValidacionAdmin.validarUsuario(
                        form.nombreCompleto, form.usuario, form.password, form.rol), callback)) {
            return;
        }
        String usuario = Credenciales.normalizarUsuario(form.usuario);
        usuarios.existeNombreUsuario(usuario, existe -> {
            if (!existe.esExito()) {
                callback.alCompletar(Resultado.error(existe.getError()));
                return;
            }
            if (Boolean.TRUE.equals(existe.getDato())) {
                callback.alCompletar(Resultado.error(ErrorApp.USUARIO_DUPLICADO));
                return;
            }
            auth.crearCuentaPersonal(usuario, form.password, cuenta -> {
                if (!cuenta.esExito()) {
                    callback.alCompletar(Resultado.error(cuenta.getError()));
                    return;
                }
                String uid = cuenta.getDato();
                Usuario nuevo = new Usuario(form.nombreCompleto.trim(), usuario, form.rol);
                usuarios.guardar(uid, nuevo, guardado -> {
                    if (!guardado.esExito()) {
                        callback.alCompletar(Resultado.error(guardado.getError()));
                        return;
                    }
                    nuevo.setId(uid);
                    callback.alCompletar(Resultado.exito(nuevo));
                });
            });
        });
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
}
