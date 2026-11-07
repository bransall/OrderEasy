package com.example.ordereasy.data.repository;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.data.model.Usuario;
import com.example.ordereasy.data.remote.ConsultaLiveData;
import com.example.ordereasy.data.remote.UsuarioRemote;
import com.example.ordereasy.util.Credenciales;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Datos del personal (colección usuarios). */
public class UsuarioRepository {

    private final UsuarioRemote remote;

    public UsuarioRepository(UsuarioRemote remote) {
        this.remote = remote;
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

    /** Crea o reemplaza el documento usuarios/{uid}. */
    public void guardar(String uid, Usuario usuario, ResultadoCallback<Void> callback) {
        Tareas.entregar(remote.guardar(uid, usuario), callback);
    }

    public void actualizarDatos(String uid, String nombre, Rol rol, ResultadoCallback<Void> callback) {
        Map<String, Object> campos = new HashMap<>();
        campos.put("nombre", nombre);
        campos.put("rol", rol.name());
        Tareas.entregar(remote.actualizar(uid, campos), callback);
    }

    /** Activar o desactivar. Un usuario desactivado no puede usar la app (lo bloquean las reglas). */
    public void cambiarActivo(String uid, boolean activo, ResultadoCallback<Void> callback) {
        Map<String, Object> campos = new HashMap<>();
        campos.put("activo", activo);
        Tareas.entregar(remote.actualizar(uid, campos), callback);
    }
}
