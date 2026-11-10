package com.example.ordereasy.ui.cocina;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.ContenedorDependencias;
import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.domain.usecase.cocina.ActualizarTiempoEstimado;
import com.example.ordereasy.domain.usecase.cocina.IniciarPreparacion;
import com.example.ordereasy.domain.usecase.cocina.MarcarLista;
import com.example.ordereasy.domain.usecase.personal.VerOrden;
import com.example.ordereasy.ui.comun.Evento;
import com.example.ordereasy.util.Resultado;

/** Estado de "Detalle de orden" (cocina). La orden llega en tiempo real. */
public class DetalleCocinaViewModel extends ViewModel {

    private final VerOrden verOrden;
    private final IniciarPreparacion iniciarPreparacion;
    private final ActualizarTiempoEstimado actualizarTiempo;
    private final MarcarLista marcarLista;

    private LiveData<Resultado<Orden>> orden;
    private final MutableLiveData<Boolean> procesando = new MutableLiveData<>(false);
    private final MutableLiveData<Evento<String>> mensaje = new MutableLiveData<>();

    public DetalleCocinaViewModel() {
        ContenedorDependencias c = OrderEasyApp.getInstancia().getContenedor();
        verOrden = c.getVerOrden();
        iniciarPreparacion = c.getIniciarPreparacion();
        actualizarTiempo = c.getActualizarTiempoEstimado();
        marcarLista = c.getMarcarLista();
    }

    public LiveData<Resultado<Orden>> orden(String ordenId) {
        if (orden == null) {
            orden = verOrden.escuchar(ordenId);
        }
        return orden;
    }

    public LiveData<Boolean> getProcesando() { return procesando; }
    public LiveData<Evento<String>> getMensaje() { return mensaje; }

    public void iniciar(String ordenId, int minutos) {
        ejecutar(cb -> iniciarPreparacion.ejecutar(ordenId, minutos, cb), null);
    }

    public void actualizarMinutos(String ordenId, int minutos, String textoListo) {
        ejecutar(cb -> actualizarTiempo.ejecutar(ordenId, minutos, cb), textoListo);
    }

    public void marcarLista(String ordenId) {
        ejecutar(cb -> marcarLista.ejecutar(ordenId, cb), null);
    }

    /** Evita dobles toques y entrega el error (o un aviso de éxito) como mensaje. */
    private void ejecutar(Accion accion, String textoExito) {
        if (Boolean.TRUE.equals(procesando.getValue())) {
            return;
        }
        procesando.setValue(true);
        accion.con(r -> {
            procesando.setValue(false);
            if (!r.esExito()) {
                mensaje.setValue(new Evento<>(r.getMensaje()));
            } else if (textoExito != null) {
                mensaje.setValue(new Evento<>(textoExito));
            }
        });
    }

    private interface Accion {
        void con(com.example.ordereasy.util.ResultadoCallback<Orden> callback);
    }
}
