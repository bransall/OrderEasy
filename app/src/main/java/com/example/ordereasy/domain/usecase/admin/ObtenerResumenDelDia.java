package com.example.ordereasy.domain.usecase.admin;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.model.Mesa;
import com.example.ordereasy.data.repository.MesaRepository;
import com.example.ordereasy.data.repository.OrdenRepository;
import com.example.ordereasy.session.SesionPersonal;
import com.example.ordereasy.util.Periodo;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

import java.util.Date;
import java.util.List;

/**
 * Panel principal: "Hola, Administrador", Órdenes hoy, Mesas ocupadas (5/10) e Ingresos hoy.
 * Las mesas llegan en tiempo real; los totales se calculan en el servidor y la pantalla los
 * vuelve a pedir cada vez que se muestra (onResume).
 */
public class ObtenerResumenDelDia {

    private final OrdenRepository ordenes;
    private final MesaRepository mesas;
    private final SesionPersonal sesion;

    public ObtenerResumenDelDia(OrdenRepository ordenes, MesaRepository mesas, SesionPersonal sesion) {
        this.ordenes = ordenes;
        this.mesas = mesas;
        this.sesion = sesion;
    }

    /** "Hola, Administrador" */
    public String saludo() {
        String nombre = sesion.getNombre();
        return "Hola, " + (nombre == null || nombre.trim().isEmpty() ? "Administrador" : nombre.trim());
    }

    public LiveData<Resultado<List<Mesa>>> mesas() {
        return mesas.escucharTodas();
    }

    /** Pide los dos totales al servidor y responde cuando llegan ambos. */
    public void cargarTotales(ResultadoCallback<ResumenDia> callback) {
        Date hoy = Periodo.HOY.desde(System.currentTimeMillis());
        ordenes.contarCreadasDesde(hoy, conteo -> {
            if (!conteo.esExito()) {
                callback.alCompletar(Resultado.error(conteo.getError()));
                return;
            }
            ordenes.sumarIngresosDesde(hoy, suma -> {
                if (!suma.esExito()) {
                    callback.alCompletar(Resultado.error(suma.getError()));
                    return;
                }
                callback.alCompletar(Resultado.exito(new ResumenDia(conteo.getDato(), suma.getDato())));
            });
        });
    }

    /** "5/10" */
    public static String textoMesasOcupadas(List<Mesa> lista) {
        if (lista == null) {
            return "0/0";
        }
        int ocupadas = 0;
        for (Mesa mesa : lista) {
            if (!mesa.estaLibre()) {
                ocupadas++;
            }
        }
        return ocupadas + "/" + lista.size();
    }
}
