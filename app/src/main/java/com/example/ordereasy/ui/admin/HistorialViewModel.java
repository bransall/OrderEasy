package com.example.ordereasy.ui.admin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.repository.PaginaOrdenes;
import com.example.ordereasy.domain.usecase.admin.ObtenerHistorial;
import com.example.ordereasy.ui.comun.Evento;
import com.example.ordereasy.util.Periodo;
import com.example.ordereasy.util.Resultado;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Estado de "Historial de órdenes". Junta las páginas que se van cargando; al cambiar de filtro
 * empieza de nuevo. Las respuestas de un filtro anterior que lleguen tarde se descartan.
 */
public class HistorialViewModel extends ViewModel {

    private final ObtenerHistorial historial;

    private final MutableLiveData<Periodo> periodo = new MutableLiveData<>();
    private final MutableLiveData<List<Orden>> ordenes = new MutableLiveData<>();
    private final MutableLiveData<Boolean> cargando = new MutableLiveData<>(false);
    private final MutableLiveData<Evento<String>> mensaje = new MutableLiveData<>();

    private final List<Orden> acumuladas = new ArrayList<>();
    private PaginaOrdenes ultimaPagina;
    /** Sube con cada cambio de filtro para reconocer respuestas viejas. */
    private int consulta;

    public HistorialViewModel() {
        historial = OrderEasyApp.getInstancia().getContenedor().getObtenerHistorial();
        elegir(Periodo.HOY);
    }

    public LiveData<Periodo> getPeriodo() { return periodo; }
    /** null mientras llega la primera página. */
    public LiveData<List<Orden>> getOrdenes() { return ordenes; }
    public LiveData<Boolean> getCargando() { return cargando; }
    public LiveData<Evento<String>> getMensaje() { return mensaje; }

    public void elegir(Periodo nuevo) {
        if (nuevo == periodo.getValue()) {
            return;
        }
        periodo.setValue(nuevo);
        int esta = ++consulta;
        acumuladas.clear();
        ultimaPagina = null;
        ordenes.setValue(null);
        cargando.setValue(true);
        historial.primeraPagina(nuevo, r -> recibir(esta, r));
    }

    /** La pantalla lo llama al acercarse al final de la lista. */
    public void cargarMas() {
        if (Boolean.TRUE.equals(cargando.getValue()) || ultimaPagina == null || !ultimaPagina.hayMas()) {
            return;
        }
        int esta = consulta;
        cargando.setValue(true);
        historial.siguientePagina(ultimaPagina, r -> recibir(esta, r));
    }

    private void recibir(int deConsulta, Resultado<PaginaOrdenes> r) {
        if (deConsulta != consulta) {
            return;
        }
        cargando.setValue(false);
        if (!r.esExito()) {
            mensaje.setValue(new Evento<>(r.getMensaje()));
            if (ordenes.getValue() == null) {
                ordenes.setValue(Collections.emptyList());
            }
            return;
        }
        ultimaPagina = r.getDato();
        acumuladas.addAll(ultimaPagina.getOrdenes());
        ordenes.setValue(new ArrayList<>(acumuladas));
    }
}
