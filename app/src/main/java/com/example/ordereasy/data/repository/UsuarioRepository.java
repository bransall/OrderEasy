package com.example.ordereasy.data.repository;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.dao.UsuarioDao;
import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.data.model.Usuario;
import com.example.ordereasy.data.remote.ConsultaLiveData;
import com.example.ordereasy.data.remote.UsuarioRemote;
import com.example.ordereasy.util.Credenciales;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

import java.util.List;

/** Datos del personal (colección usuarios). */
public class UsuarioRepository {

    private final UsuarioRemote remote;
    private final UsuarioDao usuarioDao;

    /**
     * @param remote     lecturas desde Firestore (perfil al iniciar sesión, lista en tiempo real)
     * @param usuarioDao altas, cambios, bajas y registro a través de la API REST
     */
    public UsuarioRepository(UsuarioRemote remote, UsuarioDao usuarioDao) {
        this.remote = remote;
        this.usuarioDao = usuarioDao;
    }

    // ---------- Escrituras: API REST mediante el DAO ----------

    /** El admin crea un empleado activo (cuenta de Authentication + perfil, en el servidor). */
    public void crear(String nombre, String usuario, String password, Rol rol, ResultadoCallback<Usuario> callback) {
        usuarioDao.crear(nombre, usuario, password, rol, callback);
    }

    /** "Crear cuenta": el empleado se registra y queda pendiente de aprobación. */
    public void registrar(String nombre, String usuario, String password, Rol rol, ResultadoCallback<Usuario> callback) {
        usuarioDao.registrar(nombre, usuario, password, rol, callback);
    }

    /** Elimina la cuenta y el perfil. */
    public void eliminar(String uid, ResultadoCallback<Void> callback) {
        usuarioDao.eliminar(uid, callback);
    }

    /** Devuelve el usuario, o éxito con null si no existe su documento. */
    public void obtener(String uid, ResultadoCallback<Usuario> callback) {
        Tareas.entregar(remote.obtener(uid),
                doc -> doc.exists() ? doc.toObject(Usuario.class) : null, callback);
    }

    /** Lista del personal en tiempo real, por nombre (Gestión de usuarios). */
    public LiveData<Resultado<List<Usuario>>> escucharTodos() {
        return new ConsultaLiveData<>(remote.todos(), Usuario.class);
    }

    public void existeNombreUsuario(String usuario, ResultadoCallback<Boolean> callback) {
        Tareas.entregar(remote.buscarPorUsuario(Credenciales.normalizarUsuario(usuario)),
                consulta -> !consulta.isEmpty(), callback);
    }

    public void actualizarDatos(String uid, String nombre, Rol rol, ResultadoCallback<Void> callback) {
        usuarioDao.actualizar(uid, nombre, rol, callback);
    }

    /** Activar (o aprobar una cuenta pendiente) o desactivar. Un usuario desactivado no puede usar la app. */
    public void cambiarActivo(String uid, boolean activo, ResultadoCallback<Void> callback) {
        usuarioDao.cambiarActivo(uid, activo, callback);
    }
}
