package com.example.ordereasy.data.dao;

import com.example.ordereasy.data.api.ApiEasyOrder;
import com.example.ordereasy.data.api.ClienteApi;
import com.example.ordereasy.data.api.Dtos;
import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.data.model.Usuario;
import com.example.ordereasy.util.ResultadoCallback;

/** {@link UsuarioDao} sobre la API REST (/usuarios y /registro). */
public class UsuarioDaoRest implements UsuarioDao {

    private final ApiEasyOrder api;

    public UsuarioDaoRest(ApiEasyOrder api) {
        this.api = api;
    }

    @Override
    public void crear(String nombre, String usuario, String password, Rol rol, ResultadoCallback<Usuario> callback) {
        ClienteApi.entregar(api.crearUsuario(new Dtos.UsuarioSolicitud(nombre, usuario, password, rol.name())),
                UsuarioDaoRest::aUsuario, callback);
    }

    @Override
    public void registrar(String nombre, String usuario, String password, Rol rol, ResultadoCallback<Usuario> callback) {
        ClienteApi.entregar(api.registrar(new Dtos.UsuarioSolicitud(nombre, usuario, password, rol.name())),
                UsuarioDaoRest::aUsuario, callback);
    }

    @Override
    public void actualizar(String uid, String nombre, Rol rol, ResultadoCallback<Void> callback) {
        ClienteApi.entregarSinDato(api.actualizarUsuario(uid, new Dtos.DatosUsuario(nombre, rol.name())), callback);
    }

    @Override
    public void cambiarActivo(String uid, boolean activo, ResultadoCallback<Void> callback) {
        ClienteApi.entregarSinDato(api.cambiarActivo(uid, new Dtos.Activo(activo)), callback);
    }

    @Override
    public void eliminar(String uid, ResultadoCallback<Void> callback) {
        ClienteApi.entregarSinDato(api.eliminarUsuario(uid), callback);
    }

    private static Usuario aUsuario(Dtos.UsuarioRespuesta r) {
        Usuario u = new Usuario(r.nombre, r.usuario, Rol.valueOf(r.rol));
        u.setId(r.id);
        u.setActivo(r.activo);
        u.setPendiente(r.pendiente);
        return u;
    }
}
