package com.example.ordereasy.ui.mesero;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.ContenedorDependencias;
import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.domain.usecase.personal.CerrarSesion;
import com.example.ordereasy.util.Resultado;

import java.util.List;

/** Estado de "Órdenes listas para entregar". */
public class OrdenesListasViewModel extends ViewModel {

    private final LiveData<Resultado<List<Orden>>> ordenes;
    private final CerrarSesion cerrarSesion;

    public OrdenesListasViewModel() {
        ContenedorDependencias c = OrderEasyApp.getInstancia().getContenedor();
        ordenes = c.getObtenerOrdenesListas().escuchar();
        cerrarSesion = c.getCerrarSesion();
    }

    public LiveData<Resultado<List<Orden>>> getOrdenes() { return ordenes; }

    public void salir() {
        cerrarSesion.ejecutar();
    }
}
