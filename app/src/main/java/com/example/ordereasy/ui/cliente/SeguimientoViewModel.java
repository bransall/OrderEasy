package com.example.ordereasy.ui.cliente;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.ContenedorDependencias;
import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.data.enums.EstadoVisita;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.domain.reglas.DetectorCambiosEstado;
import com.example.ordereasy.domain.usecase.cliente.SeguirOrdenes;
import com.example.ordereasy.domain.usecase.cliente.TerminarVisita;
import com.example.ordereasy.ui.comun.Evento;
import com.example.ordereasy.util.Resultado;

import java.util.List;

/**
 * Estado del "Seguimiento". Escucha las órdenes y la visita en tiempo real y genera los avisos
 * "se está preparando" / "está lista". El detector vive en el ViewModel, así que al girar la
 * pantalla no se repiten avisos.
 */
public class SeguimientoViewModel extends ViewModel {

    private final SeguirOrdenes seguir;
    private final TerminarVisita terminarVisita;
    private final DetectorCambiosEstado detector;

    private final MediatorLiveData<Resultado<List<Orden>>> ordenes = new MediatorLiveData<>();
    private final MediatorLiveData<Evento<Boolean>> visitaCerradaPorFuera = new MediatorLiveData<>();
    private final MutableLiveData<Evento<String>> aviso = new MutableLiveData<>();
    private final MutableLiveData<String> ordenElegidaId = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> terminando = new MutableLiveData<>(false);
    private final MutableLiveData<Evento<String>> error = new MutableLiveData<>();
    private final MutableLiveData<Evento<EstadoVisita>> visitaTerminada = new MutableLiveData<>();

    public SeguimientoViewModel() {
        ContenedorDependencias c = OrderEasyApp.getInstancia().getContenedor();
        seguir = c.getSeguirOrdenes();
        terminarVisita = c.getTerminarVisita();
        detector = seguir.nuevoDetector();

        ordenes.addSource(seguir.ordenes(), r -> {
            if (r.esExito()) {
                for (DetectorCambiosEstado.Aviso a : detector.procesar(r.getDato())) {
                    aviso.setValue(new Evento<>(a.getMensaje()));
                }
            }
            ordenes.setValue(r);
        });
        visitaCerradaPorFuera.addSource(seguir.visita(), r -> {
            if (SeguirOrdenes.visitaTerminada(r)) {
                seguir.olvidarVisita();
                visitaCerradaPorFuera.setValue(new Evento<>(true));
            }
        });
    }

    public boolean hayVisita() { return seguir.hayVisitaActiva(); }
    public int getMesaNumero() { return seguir.mesaNumero(); }
    public LiveData<Resultado<List<Orden>>> getOrdenes() { return ordenes; }
    public LiveData<Evento<Boolean>> getVisitaCerradaPorFuera() { return visitaCerradaPorFuera; }
    public LiveData<Evento<String>> getAviso() { return aviso; }
    public LiveData<String> getOrdenElegidaId() { return ordenElegidaId; }
    public LiveData<Boolean> getTerminando() { return terminando; }
    public LiveData<Evento<String>> getError() { return error; }
    public LiveData<Evento<EstadoVisita>> getVisitaTerminada() { return visitaTerminada; }

    public void elegirOrden(String ordenId) {
        ordenElegidaId.setValue(ordenId);
    }

    /** La orden que se muestra: la elegida, o la más reciente si no se eligió ninguna. */
    public static Orden ordenAMostrar(List<Orden> lista, String elegidaId) {
        if (lista == null || lista.isEmpty()) {
            return null;
        }
        if (elegidaId != null) {
            for (Orden o : lista) {
                if (elegidaId.equals(o.getId())) {
                    return o;
                }
            }
        }
        return lista.get(lista.size() - 1);
    }

    public void terminar() {
        if (Boolean.TRUE.equals(terminando.getValue())) {
            return;
        }
        terminando.setValue(true);
        terminarVisita.ejecutar(r -> {
            terminando.setValue(false);
            if (r.esExito()) {
                visitaTerminada.setValue(new Evento<>(r.getDato()));
            } else {
                error.setValue(new Evento<>(r.getMensaje()));
            }
        });
    }
}
