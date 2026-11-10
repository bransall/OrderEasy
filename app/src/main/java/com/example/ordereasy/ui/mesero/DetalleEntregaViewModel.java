package com.example.ordereasy.ui.mesero;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.ContenedorDependencias;
import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.domain.usecase.mesero.MarcarEntregada;
import com.example.ordereasy.domain.usecase.personal.VerOrden;
import com.example.ordereasy.ui.comun.Evento;
import com.example.ordereasy.util.Resultado;

import java.util.HashSet;
import java.util.Set;

/**
 * Estado de "Detalle de entrega". Guarda qué productos marcó el mesero (sobrevive a la rotación);
 * esa revisión es solo visual y no se guarda en Firestore.
 */
public class DetalleEntregaViewModel extends ViewModel {

    private final VerOrden verOrden;
    private final MarcarEntregada marcarEntregada;

    private LiveData<Resultado<Orden>> orden;
    private final Set<Integer> marcados = new HashSet<>();
    private final MutableLiveData<Boolean> procesando = new MutableLiveData<>(false);
    private final MutableLiveData<Evento<String>> error = new MutableLiveData<>();
    private final MutableLiveData<Evento<Orden>> entregada = new MutableLiveData<>();

    public DetalleEntregaViewModel() {
        ContenedorDependencias c = OrderEasyApp.getInstancia().getContenedor();
        verOrden = c.getVerOrden();
        marcarEntregada = c.getMarcarEntregada();
    }

    public LiveData<Resultado<Orden>> orden(String ordenId) {
        if (orden == null) {
            orden = verOrden.escuchar(ordenId);
        }
        return orden;
    }

    public LiveData<Boolean> getProcesando() { return procesando; }
    public LiveData<Evento<String>> getError() { return error; }
    public LiveData<Evento<Orden>> getEntregada() { return entregada; }

    public boolean estaMarcado(int posicion) {
        return marcados.contains(posicion);
    }

    public void alternar(int posicion) {
        if (!marcados.remove(posicion)) {
            marcados.add(posicion);
        }
    }

    public boolean todosMarcados(int total) {
        for (int i = 0; i < total; i++) {
            if (!marcados.contains(i)) {
                return false;
            }
        }
        return total > 0;
    }

    public void entregar(String ordenId) {
        if (Boolean.TRUE.equals(procesando.getValue())) {
            return;
        }
        procesando.setValue(true);
        marcarEntregada.ejecutar(ordenId, r -> {
            procesando.setValue(false);
            if (r.esExito()) {
                entregada.setValue(new Evento<>(r.getDato()));
            } else {
                error.setValue(new Evento<>(r.getMensaje()));
            }
        });
    }
}
