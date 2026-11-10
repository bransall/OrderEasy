package com.example.ordereasy.ui.admin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.ContenedorDependencias;
import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.domain.usecase.admin.CargarDatosIniciales;
import com.example.ordereasy.domain.usecase.admin.ObtenerResumenDelDia;
import com.example.ordereasy.domain.usecase.personal.CerrarSesion;
import com.example.ordereasy.ui.comun.Evento;
import com.example.ordereasy.util.Formato;

/** Estado del "Panel principal" del admin. */
public class PanelAdminViewModel extends ViewModel {

    private final ObtenerResumenDelDia resumen;
    private final CargarDatosIniciales cargarDatos;
    private final CerrarSesion cerrarSesion;

    private final MutableLiveData<String> ordenesHoy = new MutableLiveData<>();
    private final MutableLiveData<String> ingresosHoy = new MutableLiveData<>();
    private final LiveData<String> mesasOcupadas;
    private final MutableLiveData<Boolean> cargandoDatos = new MutableLiveData<>(false);
    private final MutableLiveData<Evento<String>> mensaje = new MutableLiveData<>();
    private final MutableLiveData<Evento<Boolean>> datosCargados = new MutableLiveData<>();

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
    }

    public String getSaludo() { return resumen.saludo(); }
    public LiveData<String> getOrdenesHoy() { return ordenesHoy; }
    public LiveData<String> getIngresosHoy() { return ingresosHoy; }
    public LiveData<String> getMesasOcupadas() { return mesasOcupadas; }
    public boolean puedeCargarDatos() { return cargarDatos.estaHabilitada(); }
    public LiveData<Boolean> getCargandoDatos() { return cargandoDatos; }
    public LiveData<Evento<String>> getMensaje() { return mensaje; }
    public LiveData<Evento<Boolean>> getDatosCargados() { return datosCargados; }

    /** Se llama cada vez que el panel se muestra, para tener los totales al día. */
    public void actualizarTotales() {
        resumen.cargarTotales(r -> {
            if (r.esExito()) {
                ordenesHoy.setValue(String.valueOf(r.getDato().getOrdenesHoy()));
                ingresosHoy.setValue(Formato.precio(r.getDato().getIngresosCentavos()));
            } else {
                mensaje.setValue(new Evento<>(r.getMensaje()));
            }
        });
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
                actualizarTotales();
            } else {
                mensaje.setValue(new Evento<>(r.getMensaje()));
            }
        });
    }

    public void salir() {
        cerrarSesion.ejecutar();
    }
}
