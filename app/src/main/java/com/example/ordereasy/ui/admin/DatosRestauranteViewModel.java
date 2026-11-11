package com.example.ordereasy.ui.admin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.data.model.DatosRestaurante;
import com.example.ordereasy.domain.usecase.admin.GestionarRestaurante;
import com.example.ordereasy.ui.comun.Evento;
import com.example.ordereasy.util.Resultado;

/** Estado de "Datos del restaurante". */
public class DatosRestauranteViewModel extends ViewModel {

    private final GestionarRestaurante gestionar;
    private final MutableLiveData<Boolean> guardando = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Evento<String>> guardado = new MutableLiveData<>();

    public DatosRestauranteViewModel() {
        gestionar = OrderEasyApp.getInstancia().getContenedor().getGestionarRestaurante();
    }

    /** El nombre que ya tiene el teléfono, para llenar el campo al instante. */
    public String getNombreGuardado() { return gestionar.nombreGuardado(); }
    public LiveData<Resultado<DatosRestaurante>> getDatos() { return gestionar.escuchar(); }
    public LiveData<Boolean> getGuardando() { return guardando; }
    public LiveData<String> getError() { return error; }
    public LiveData<Evento<String>> getGuardado() { return guardado; }

    public void guardar(String nombre) {
        if (Boolean.TRUE.equals(guardando.getValue())) {
            return;
        }
        guardando.setValue(true);
        error.setValue(null);
        gestionar.guardar(nombre, r -> {
            guardando.setValue(false);
            if (r.esExito()) {
                guardado.setValue(new Evento<>(r.getDato()));
            } else {
                error.setValue(r.getMensaje());
            }
        });
    }
}
