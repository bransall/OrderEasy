package com.example.ordereasy.ui.admin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.domain.usecase.admin.FormularioUsuario;
import com.example.ordereasy.domain.usecase.admin.GestionarUsuarios;
import com.example.ordereasy.ui.comun.Evento;

/** Estado de "Nuevo usuario" / "Editar usuario". */
public class FormularioUsuarioViewModel extends ViewModel {

    private final GestionarUsuarios gestionar;
    private final MutableLiveData<Rol> rol = new MutableLiveData<>();
    private final MutableLiveData<Boolean> guardando = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    /** Nombre de usuario creado, o "" si fue una edición. */
    private final MutableLiveData<Evento<String>> guardado = new MutableLiveData<>();

    private String uid;
    private boolean iniciado;

    public FormularioUsuarioViewModel() {
        gestionar = OrderEasyApp.getInstancia().getContenedor().getGestionarUsuarios();
    }

    public LiveData<Rol> getRol() { return rol; }
    public LiveData<Boolean> getGuardando() { return guardando; }
    public LiveData<String> getError() { return error; }
    public LiveData<Evento<String>> getGuardado() { return guardado; }

    public boolean esEdicion() { return uid != null; }

    /** Solo la primera vez. En un usuario nuevo no hay rol elegido hasta que el admin toque un chip. */
    public void iniciar(String uid, Rol rolActual) {
        if (iniciado) {
            return;
        }
        iniciado = true;
        this.uid = uid;
        rol.setValue(rolActual);
    }

    public void elegirRol(Rol elegido) {
        rol.setValue(elegido);
    }

    public void guardar(String nombre, String usuario, String password) {
        if (Boolean.TRUE.equals(guardando.getValue())) {
            return;
        }
        guardando.setValue(true);
        error.setValue(null);
        if (esEdicion()) {
            gestionar.actualizar(uid, nombre, rol.getValue(), r -> {
                guardando.setValue(false);
                if (r.esExito()) {
                    guardado.setValue(new Evento<>(""));
                } else {
                    error.setValue(r.getMensaje());
                }
            });
            return;
        }
        FormularioUsuario form = new FormularioUsuario();
        form.nombreCompleto = nombre;
        form.usuario = usuario;
        form.password = password;
        form.rol = rol.getValue();
        gestionar.crear(form, r -> {
            guardando.setValue(false);
            if (r.esExito()) {
                guardado.setValue(new Evento<>(r.getDato().getUsuario()));
            } else {
                error.setValue(r.getMensaje());
            }
        });
    }
}
