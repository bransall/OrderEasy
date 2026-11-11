package com.example.ordereasy.ui.admin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.ContenedorDependencias;
import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.model.Visita;
import com.example.ordereasy.domain.usecase.admin.CargarDatosIniciales;
import com.example.ordereasy.domain.usecase.admin.ObtenerResumenDelDia;
import com.example.ordereasy.domain.usecase.admin.ResumenDia;
import com.example.ordereasy.domain.usecase.personal.CerrarSesion;
import com.example.ordereasy.ui.comun.Evento;
import com.example.ordereasy.util.Formato;
import com.example.ordereasy.util.Resultado;

import java.util.Date;
import java.util.List;

/**
 * Estado del "Panel principal" del admin. Las mesas, las órdenes y los cobros del día llegan en
 * tiempo real: una orden nueva o una entrega cambia las tarjetas al momento.
 */
public class PanelAdminViewModel extends ViewModel {

    private final ObtenerResumenDelDia resumen;
    private final CargarDatosIniciales cargarDatos;
    private final CerrarSesion cerrarSesion;

    private final MediatorLiveData<ResumenDia> totales = new MediatorLiveData<>();
    private final LiveData<String> mesasOcupadas;
    private final MutableLiveData<Boolean> cargandoDatos = new MutableLiveData<>(false);
    private final MutableLiveData<Evento<String>> mensaje = new MutableLiveData<>();
    private final MutableLiveData<Evento<Boolean>> datosCargados = new MutableLiveData<>();

    /** Día que se está escuchando y sus dos consultas (se cambian al pasar la medianoche). */
    private Date diaEscuchado;
    private LiveData<Resultado<List<Orden>>> ordenesDelDia;
    private LiveData<Resultado<List<Visita>>> visitasDelDia;
    private List<Orden> ultimasOrdenes;
    private List<Visita> ultimasVisitas;
    private String ultimoError;

    public PanelAdminViewModel() {
        ContenedorDependencias c = OrderEasyApp.getInstancia().getContenedor();
        resumen = c.getObtenerResumenDelDia();
        cargarDatos = c.getCargarDatosIniciales();
        cerrarSesion = c.getCerrarSesion();
        // Las mesas llegan en tiempo real: "5/10" cambia solo cuando un cliente ocupa o libera una.
        MediatorLiveData<String> mesas = new MediatorLiveData<>();
        mesas.addSource(resumen.mesas(), r -> {
            if (r.esExito()) {
                mesas.setValue(ObtenerResumenDelDia.textoMesasOcupadas(r.getDato()));
            }
        });
        mesasOcupadas = mesas;
        actualizarTotales();
    }

    public String getSaludo() { return resumen.saludo(); }
    /** Órdenes hoy, ingresos hoy y cobros por forma de pago. */
    public LiveData<ResumenDia> getTotales() { return totales; }
    public LiveData<String> getMesasOcupadas() { return mesasOcupadas; }
    public boolean puedeCargarDatos() { return cargarDatos.estaHabilitada(); }
    public LiveData<Boolean> getCargandoDatos() { return cargandoDatos; }
    public LiveData<Evento<String>> getMensaje() { return mensaje; }
    public LiveData<Evento<Boolean>> getDatosCargados() { return datosCargados; }

    /** "$12.50" */
    public static String precio(long centavos) {
        return Formato.precio(centavos);
    }

    /**
     * Empieza a escuchar el día de hoy. Se llama al crear el panel y cada vez que se muestra:
     * si ya pasó la medianoche, cambia al día nuevo; si no, no hace nada (la escucha sigue activa).
     */
    public void actualizarTotales() {
        Date hoy = ObtenerResumenDelDia.inicioDeHoy();
        if (hoy.equals(diaEscuchado)) {
            return;
        }
        if (ordenesDelDia != null) {
            totales.removeSource(ordenesDelDia);
            totales.removeSource(visitasDelDia);
        }
        diaEscuchado = hoy;
        ultimasOrdenes = null;
        ultimasVisitas = null;
        ordenesDelDia = resumen.ordenesDesde(hoy);
        visitasDelDia = resumen.visitasTerminadasDesde(hoy);
        totales.addSource(ordenesDelDia, r -> {
            if (r.esExito()) {
                ultimasOrdenes = r.getDato();
                recalcular();
            } else {
                avisarError(r.getMensaje());
            }
        });
        totales.addSource(visitasDelDia, r -> {
            if (r.esExito()) {
                ultimasVisitas = r.getDato();
                recalcular();
            } else {
                avisarError(r.getMensaje());
            }
        });
    }

    private void recalcular() {
        ultimoError = null;
        totales.setValue(ObtenerResumenDelDia.calcular(ultimasOrdenes, ultimasVisitas));
    }

    /** El mismo error de una escucha no se repite en cada cambio. */
    private void avisarError(String texto) {
        if (texto != null && !texto.equals(ultimoError)) {
            ultimoError = texto;
            mensaje.setValue(new Evento<>(texto));
        }
    }

    public void cargarDatosDeEjemplo() {
        if (Boolean.TRUE.equals(cargandoDatos.getValue())) {
            return;
        }
        cargandoDatos.setValue(true);
        cargarDatos.ejecutar(r -> {
            cargandoDatos.setValue(false);
            if (r.esExito()) {
                datosCargados.setValue(new Evento<>(true));
            } else {
                mensaje.setValue(new Evento<>(r.getMensaje()));
            }
        });
    }

    public void salir() {
        cerrarSesion.ejecutar();
    }
}
