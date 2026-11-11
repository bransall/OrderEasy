package com.example.ordereasy.ui.cliente;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.ContenedorDependencias;
import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.data.enums.EstadoVisita;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.model.Visita;
import com.example.ordereasy.domain.reglas.DetectorCambiosEstado;
import com.example.ordereasy.domain.usecase.cliente.PedirCuenta;
import com.example.ordereasy.domain.usecase.cliente.SeguirOrdenes;
import com.example.ordereasy.domain.usecase.cliente.TerminarVisita;
import com.example.ordereasy.ui.comun.Evento;
import com.example.ordereasy.util.Resultado;

import java.util.List;

/**
 * Estado del "Seguimiento". Escucha las órdenes y la visita en tiempo real, genera los avisos
 * "se está preparando" / "está lista" y maneja el cierre: "Terminar visita" sin consumo o
 * "Pedir la cuenta" con consumo (y la espera hasta que el mesero cobra).
 * El detector vive en el ViewModel, así que al girar la pantalla no se repiten avisos.
 */
public class SeguimientoViewModel extends ViewModel {

    private final SeguirOrdenes seguir;
    private final TerminarVisita terminarVisita;
    private final PedirCuenta pedirCuenta;
    private final DetectorCambiosEstado detector;

    private final MediatorLiveData<Resultado<List<Orden>>> ordenes = new MediatorLiveData<>();
    private final MediatorLiveData<EstadoVisita> estadoVisita = new MediatorLiveData<>();
    /** La visita terminó por fuera de esta pantalla: cobrada por el mesero o cerrada por el admin. */
    private final MutableLiveData<Evento<Visita>> visitaFinalizada = new MutableLiveData<>();
    private final MutableLiveData<Evento<String>> aviso = new MutableLiveData<>();
    private final MutableLiveData<String> ordenElegidaId = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> procesando = new MutableLiveData<>(false);
    private final MutableLiveData<Evento<String>> error = new MutableLiveData<>();
    private final MutableLiveData<Evento<EstadoVisita>> visitaTerminada = new MutableLiveData<>();

    /** Mientras el propio cliente termina la visita, el aviso "el personal cerró tu visita" no aplica. */
    private boolean terminandoYo;
    private boolean finalizada;

    public SeguimientoViewModel() {
        ContenedorDependencias c = OrderEasyApp.getInstancia().getContenedor();
        seguir = c.getSeguirOrdenes();
        terminarVisita = c.getTerminarVisita();
        pedirCuenta = c.getPedirCuenta();
        detector = seguir.nuevoDetector();

        ordenes.addSource(seguir.ordenes(), r -> {
            if (r.esExito()) {
                for (DetectorCambiosEstado.Aviso a : detector.procesar(r.getDato())) {
                    aviso.setValue(new Evento<>(a.getMensaje()));
                }
            }
            ordenes.setValue(r);
        });
        estadoVisita.addSource(seguir.visita(), r -> {
            if (r.esExito() && r.getDato() != null && r.getDato().getEstado() != null) {
                estadoVisita.setValue(r.getDato().getEstado());
            }
            if (SeguirOrdenes.visitaTerminada(r) && !terminandoYo && !finalizada) {
                finalizada = true;
                seguir.olvidarVisita();
                visitaFinalizada.setValue(new Evento<>(r.getDato()));
            }
        });
    }

    public boolean hayVisita() { return seguir.hayVisitaActiva(); }
    public int getMesaNumero() { return seguir.mesaNumero(); }
    public LiveData<Resultado<List<Orden>>> getOrdenes() { return ordenes; }
    /** ACTIVA o CUENTA_PEDIDA mientras el cliente sigue en la mesa. */
    public LiveData<EstadoVisita> getEstadoVisita() { return estadoVisita; }
    /** null en el evento si la visita fue borrada. */
    public LiveData<Evento<Visita>> getVisitaFinalizada() { return visitaFinalizada; }
    public LiveData<Evento<String>> getAviso() { return aviso; }
    public LiveData<String> getOrdenElegidaId() { return ordenElegidaId; }
    public LiveData<Boolean> getProcesando() { return procesando; }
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

    /** "Terminar visita" (sin consumo). */
    public void terminar() {
        if (Boolean.TRUE.equals(procesando.getValue())) {
            return;
        }
        procesando.setValue(true);
        terminandoYo = true;
        terminarVisita.ejecutar(r -> {
            procesando.setValue(false);
            if (r.esExito()) {
                finalizada = true;
                visitaTerminada.setValue(new Evento<>(r.getDato()));
            } else {
                terminandoYo = false;
                error.setValue(new Evento<>(r.getMensaje()));
            }
        });
    }

    /** "Pedir la cuenta" (con consumo). La pantalla cambia sola al llegar el nuevo estado de la visita. */
    public void pedirLaCuenta() {
        if (Boolean.TRUE.equals(procesando.getValue())) {
            return;
        }
        procesando.setValue(true);
        pedirCuenta.ejecutar(r -> {
            procesando.setValue(false);
            if (!r.esExito()) {
                error.setValue(new Evento<>(r.getMensaje()));
            }
        });
    }
}
