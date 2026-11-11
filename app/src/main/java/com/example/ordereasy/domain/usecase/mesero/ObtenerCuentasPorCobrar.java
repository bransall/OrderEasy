package com.example.ordereasy.domain.usecase.mesero;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.model.Visita;
import com.example.ordereasy.data.repository.VisitaRepository;
import com.example.ordereasy.util.Formato;
import com.example.ordereasy.util.Resultado;

import java.util.List;

/** Mesas que pidieron la cuenta, la que lleva más tiempo esperando primero, en tiempo real. */
public class ObtenerCuentasPorCobrar {

    private final VisitaRepository visitas;

    public ObtenerCuentasPorCobrar(VisitaRepository visitas) {
        this.visitas = visitas;
    }

    public LiveData<Resultado<List<Visita>>> escuchar() {
        return visitas.escucharCuentasPedidas();
    }

    /** "Pidió la cuenta hace 3 min" */
    public static String textoEspera(Visita visita, long ahoraMillis) {
        if (visita.getHoraCuenta() == null) {
            return "Pidió la cuenta hace un momento";
        }
        return "Pidió la cuenta " + Formato.haceMinutos(visita.getHoraCuenta().toDate(), ahoraMillis);
    }

    /** "Cuentas · 2" del encabezado de Órdenes listas (o solo "Cuentas" si no hay). */
    public static String textoBoton(List<Visita> lista) {
        int n = lista == null ? 0 : lista.size();
        return n == 0 ? "Cuentas" : "Cuentas · " + n;
    }
}
