package com.example.ordereasy.ui.personal;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.domain.usecase.personal.RegistrarPersonal;
import com.example.ordereasy.ui.comun.Evento;

/** Estado de la pantalla "Crear cuenta" del personal. */
public class RegistroPersonalViewModel extends ViewModel {

    private final RegistrarPersonal registrar;

    private final MutableLiveData<Rol> rol = new MutableLiveData<>(Rol.COCINA);
    private final MutableLiveData<Boolean> cargando = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>(null);
    /** Se emite una vez con el usuario creado (pendiente de aprobación). */
    private final MutableLiveData<Evento<String>> creada = new MutableLiveData<>();

    public RegistroPersonalViewModel() {
        registrar = OrderEasyApp.getInstancia().getContenedor().getRegistrarPersonal();
    }

    public LiveData<Rol> getRol() { return rol; }
    public LiveData<Boolean> getCargando() { return cargando; }
    public LiveData<String> getError() { return error; }
    public LiveData<Evento<String>> getCreada() { return creada; }

    public void elegirRol(Rol nuevo) {
        rol.setValue(nuevo);
    }

    public void crear(String nombre, String usuario, String password, String confirmacion) {
        if (Boolean.TRUE.equals(cargando.getValue())) {
            return;
        }
        cargando.setValue(true);
        error.setValue(null);
        registrar.ejecutar(nombre, usuario, password, confirmacion, rol.getValue(), r -> {
            cargando.setValue(false);
            if (r.esExito()) {
                creada.setValue(new Evento<>(r.getDato().getUsuario()));
            } else {
                error.setValue(r.getMensaje());
            }
        });
    }
}
