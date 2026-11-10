package com.example.ordereasy.ui.cliente;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.ContenedorDependencias;
import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.data.model.Visita;
import com.example.ordereasy.domain.reglas.DisponibilidadMesa;
import com.example.ordereasy.domain.usecase.cliente.ConsultarMesa;
import com.example.ordereasy.domain.usecase.cliente.RegistrarLlegada;
import com.example.ordereasy.ui.comun.Evento;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.Resultado;

/** Estado de "Registro de mesa". */
public class RegistroMesaViewModel extends ViewModel {

    private final ConsultarMesa consultarMesa;
    private final RegistrarLlegada registrarLlegada;

    /** null = todavía no se consultó (campo vacío o escribiendo). */
    private final MutableLiveData<DisponibilidadMesa> disponibilidad = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> consultando = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> registrando = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>(null);
    private final MutableLiveData<Evento<Visita>> registrada = new MutableLiveData<>();
    /** Se emite si el teléfono ya tiene una visita en otra mesa. */
    private final MutableLiveData<Evento<String>> yaTieneVisita = new MutableLiveData<>();

    private int ultimoNumeroConsultado = -1;

    public RegistroMesaViewModel() {
        ContenedorDependencias c = OrderEasyApp.getInstancia().getContenedor();
        consultarMesa = c.getConsultarMesa();
        registrarLlegada = c.getRegistrarLlegada();
    }

    public LiveData<DisponibilidadMesa> getDisponibilidad() { return disponibilidad; }
    public LiveData<Boolean> getConsultando() { return consultando; }
    public LiveData<Boolean> getRegistrando() { return registrando; }
    public LiveData<String> getError() { return error; }
    public LiveData<Evento<Visita>> getRegistrada() { return registrada; }
    public LiveData<Evento<String>> getYaTieneVisita() { return yaTieneVisita; }

    /** Revisa si la mesa está libre. Se llama un momento después de que el cliente deja de escribir. */
    public void consultar(int numero) {
        ultimoNumeroConsultado = numero;
        error.setValue(null);
        if (numero <= 0) {
            disponibilidad.setValue(null);
            return;
        }
        consultando.setValue(true);
        consultarMesa.ejecutar(numero, r -> {
            if (numero != ultimoNumeroConsultado) {
                return; // llegó tarde: el cliente ya escribió otro número
            }
            consultando.setValue(false);
            if (r.esExito()) {
                disponibilidad.setValue(r.getDato());
            } else {
                disponibilidad.setValue(null);
                error.setValue(r.getMensaje());
            }
        });
    }

    public void limpiarConsulta() {
        ultimoNumeroConsultado = -1;
        disponibilidad.setValue(null);
        consultando.setValue(false);
    }

    public void registrar(int numero, String codigo) {
        if (Boolean.TRUE.equals(registrando.getValue())) {
            return;
        }
        registrando.setValue(true);
        error.setValue(null);
        registrarLlegada.ejecutar(numero, codigo, this::alRegistrar);
    }

    public void registrarDesdeQr(String contenido) {
        if (Boolean.TRUE.equals(registrando.getValue())) {
            return;
        }
        registrando.setValue(true);
        error.setValue(null);
        registrarLlegada.ejecutarDesdeQr(contenido, this::alRegistrar);
    }

    private void alRegistrar(Resultado<Visita> r) {
        registrando.setValue(false);
        if (r.esExito()) {
            registrada.setValue(new Evento<>(r.getDato()));
        } else if (r.getError() == ErrorApp.YA_TIENE_VISITA) {
            yaTieneVisita.setValue(new Evento<>(r.getMensaje()));
        } else {
            error.setValue(r.getMensaje());
        }
    }
}
