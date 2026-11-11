package com.example.ordereasy.ui.admin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.data.model.Mesa;
import com.example.ordereasy.data.model.Visita;
import com.example.ordereasy.domain.usecase.admin.GestionarMesas;
import com.example.ordereasy.ui.comun.Evento;
import com.example.ordereasy.util.ContenidoQr;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Estado de "Gestión de mesas". Los textos de éxito los arma la pantalla y llegan ya listos. */
public class MesasAdminViewModel extends ViewModel {

    private final GestionarMesas gestionar;
    private final LiveData<Resultado<List<Mesa>>> mesas;
    private final MediatorLiveData<Set<String>> cuentasPedidas = new MediatorLiveData<>();
    private final MutableLiveData<Evento<String>> mensaje = new MutableLiveData<>();
    private final MutableLiveData<Evento<ContenidoQr.DatosMesa>> qr = new MutableLiveData<>();
    private final MutableLiveData<Boolean> trabajando = new MutableLiveData<>(false);

    public MesasAdminViewModel() {
        gestionar = OrderEasyApp.getInstancia().getContenedor().getGestionarMesas();
        mesas = gestionar.mesas();
        cuentasPedidas.addSource(OrderEasyApp.getInstancia().getContenedor().getObtenerCuentasPorCobrar().escuchar(),
                r -> {
                    Set<String> ids = new HashSet<>();
                    if (r.esExito() && r.getDato() != null) {
                        for (Visita v : r.getDato()) {
                            ids.add(v.getId());
                        }
                    }
                    cuentasPedidas.setValue(ids);
                });
    }

    public LiveData<Resultado<List<Mesa>>> getMesas() { return mesas; }
    /** IDs de las visitas que pidieron la cuenta. */
    public LiveData<Set<String>> getCuentasPedidas() { return cuentasPedidas; }
    public LiveData<Evento<String>> getMensaje() { return mensaje; }
    /** Mesa y código cuyo QR hay que mostrar. */
    public LiveData<Evento<ContenidoQr.DatosMesa>> getQr() { return qr; }
    public LiveData<Boolean> getTrabajando() { return trabajando; }

    /** Número sugerido para la mesa nueva. */
    public int siguienteNumero() {
        Resultado<List<Mesa>> r = mesas.getValue();
        return GestionarMesas.siguienteNumero(r != null && r.esExito() ? r.getDato() : null);
    }

    /** Crea la mesa y enseguida muestra su QR para imprimirlo. */
    public void crear(int numero) {
        ejecutar(cb -> gestionar.crear(numero, cb));
    }

    public void verQr(int numero) {
        ejecutar(cb -> gestionar.contenidoQr(numero, cb));
    }

    public void regenerarCodigo(int numero) {
        ejecutar(cb -> gestionar.regenerarCodigo(numero, cb));
    }

    public void liberar(int numero, String textoExito) {
        trabajando.setValue(true);
        gestionar.liberar(numero, r -> avisar(r, textoExito));
    }

    public void eliminar(int numero, String textoExito) {
        trabajando.setValue(true);
        gestionar.eliminar(numero, r -> avisar(r, textoExito));
    }

    private void avisar(Resultado<Void> r, String textoExito) {
        trabajando.setValue(false);
        mensaje.setValue(new Evento<>(r.esExito() ? textoExito : r.getMensaje()));
    }

    private interface Accion {
        void con(ResultadoCallback<String> callback);
    }

    /** Ejecuta una acción que devuelve el texto del QR y lo convierte en mesa + código para el diálogo. */
    private void ejecutar(Accion accion) {
        trabajando.setValue(true);
        accion.con(r -> {
            trabajando.setValue(false);
            if (!r.esExito()) {
                mensaje.setValue(new Evento<>(r.getMensaje()));
                return;
            }
            // El texto lo generó la propia app, así que siempre se puede leer de vuelta.
            ContenidoQr.DatosMesa datos = ContenidoQr.parsear(r.getDato());
            if (datos != null) {
                qr.setValue(new Evento<>(datos));
            }
        });
    }
}
