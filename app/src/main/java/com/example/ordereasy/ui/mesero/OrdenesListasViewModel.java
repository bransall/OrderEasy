package com.example.ordereasy.ui.mesero;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.ContenedorDependencias;
import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.model.Visita;
import com.example.ordereasy.domain.usecase.personal.CerrarSesion;
import com.example.ordereasy.util.Resultado;

import java.util.List;

/** Estado de "Órdenes listas para entregar" y del aviso de cuentas por cobrar. */
public class OrdenesListasViewModel extends ViewModel {

    private final LiveData<Resultado<List<Orden>>> ordenes;
    private final LiveData<Resultado<List<Visita>>> cuentas;
    private final CerrarSesion cerrarSesion;

    public OrdenesListasViewModel() {
        ContenedorDependencias c = OrderEasyApp.getInstancia().getContenedor();
        ordenes = c.getObtenerOrdenesListas().escuchar();
        cuentas = c.getObtenerCuentasPorCobrar().escuchar();
        cerrarSesion = c.getCerrarSesion();
    }

    public LiveData<Resultado<List<Orden>>> getOrdenes() { return ordenes; }
    /** Mesas que pidieron la cuenta (para el aviso "2 mesas pidieron la cuenta"). */
    public LiveData<Resultado<List<Visita>>> getCuentas() { return cuentas; }

    public void salir() {
        cerrarSesion.ejecutar();
    }
}
