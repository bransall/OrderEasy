package com.example.ordereasy.ui.personal;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.domain.usecase.personal.IniciarSesion;
import com.example.ordereasy.ui.comun.Evento;

/** Estado de la pantalla "Acceso del personal". Sobrevive a la rotación de pantalla. */
public class AccesoPersonalViewModel extends ViewModel {

    private final IniciarSesion iniciarSesion;

    private final MutableLiveData<Rol> modulo = new MutableLiveData<>(Rol.COCINA);
    private final MutableLiveData<Boolean> cargando = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>(null);
    private final MutableLiveData<Evento<Rol>> ingreso = new MutableLiveData<>();

    public AccesoPersonalViewModel() {
        this.iniciarSesion = OrderEasyApp.getInstancia().getContenedor().getIniciarSesion();
    }

    public LiveData<Rol> getModulo() { return modulo; }
    public LiveData<Boolean> getCargando() { return cargando; }
    public LiveData<String> getError() { return error; }
    /** Se emite una vez cuando el login sale bien, con el módulo al que hay que ir. */
    public LiveData<Evento<Rol>> getIngreso() { return ingreso; }

    public void elegirModulo(Rol nuevo) {
        modulo.setValue(nuevo);
        error.setValue(null);
    }

    public void iniciarSesion(String usuario, String password, String mensajeCamposVacios) {
        if (Boolean.TRUE.equals(cargando.getValue())) {
            return;
        }
        if (usuario == null || usuario.trim().isEmpty() || password == null || password.isEmpty()) {
            error.setValue(mensajeCamposVacios);
            return;
        }
        Rol elegido = modulo.getValue();
        cargando.setValue(true);
        error.setValue(null);
        iniciarSesion.ejecutar(elegido, usuario, password, r -> {
            cargando.setValue(false);
            if (r.esExito()) {
                ingreso.setValue(new Evento<>(elegido));
            } else {
                error.setValue(r.getMensaje());
            }
        });
    }
}
