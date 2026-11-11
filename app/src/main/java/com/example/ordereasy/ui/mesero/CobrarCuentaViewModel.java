package com.example.ordereasy.ui.mesero;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.data.enums.FormaPago;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.model.Visita;
import com.example.ordereasy.domain.usecase.mesero.CobrarCuenta;
import com.example.ordereasy.ui.comun.Evento;
import com.example.ordereasy.util.Resultado;

import java.util.List;

/** Estado de "Cobrar cuenta": la visita y sus órdenes en tiempo real, la forma de pago y el cobro. */
public class CobrarCuentaViewModel extends ViewModel {

    private final CobrarCuenta cobrar;
    private final MediatorLiveData<Resultado<Visita>> visita = new MediatorLiveData<>();
    private final MediatorLiveData<Resultado<List<Orden>>> ordenes = new MediatorLiveData<>();
    private final MutableLiveData<FormaPago> formaPago = new MutableLiveData<>();
    private final MutableLiveData<Boolean> cobrando = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    /** Total cobrado. */
    private final MutableLiveData<Evento<Long>> cobrado = new MutableLiveData<>();

    private String visitaId;

    public CobrarCuentaViewModel() {
        cobrar = OrderEasyApp.getInstancia().getContenedor().getCobrarCuenta();
    }

    /** Solo la primera vez (al girar la pantalla se conservan las escuchas). */
    public void iniciar(String id) {
        if (visitaId != null || id == null) {
            return;
        }
        visitaId = id;
        visita.addSource(cobrar.visita(id), visita::setValue);
        ordenes.addSource(cobrar.ordenes(id), ordenes::setValue);
    }

    public LiveData<Resultado<Visita>> getVisita() { return visita; }
    public LiveData<Resultado<List<Orden>>> getOrdenes() { return ordenes; }
    public LiveData<FormaPago> getFormaPago() { return formaPago; }
    public LiveData<Boolean> getCobrando() { return cobrando; }
    public LiveData<String> getError() { return error; }
    public LiveData<Evento<Long>> getCobrado() { return cobrado; }

    public void elegir(FormaPago forma) {
        formaPago.setValue(forma);
        error.setValue(null);
    }

    public void cobrar() {
        if (Boolean.TRUE.equals(cobrando.getValue()) || visitaId == null) {
            return;
        }
        cobrando.setValue(true);
        error.setValue(null);
        cobrar.ejecutar(visitaId, formaPago.getValue(), r -> {
            cobrando.setValue(false);
            if (r.esExito()) {
                cobrado.setValue(new Evento<>(r.getDato()));
            } else {
                error.setValue(r.getMensaje());
            }
        });
    }
}
