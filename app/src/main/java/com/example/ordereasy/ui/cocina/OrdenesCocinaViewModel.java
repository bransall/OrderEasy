package com.example.ordereasy.ui.cocina;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.ContenedorDependencias;
import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.domain.usecase.personal.CerrarSesion;
import com.example.ordereasy.util.Resultado;

import java.util.List;

/** Estado de "Órdenes activas": RECIBIDAS y COCINANDO en tiempo real. */
public class OrdenesCocinaViewModel extends ViewModel {

    private final LiveData<Resultado<List<Orden>>> ordenes;
    private final CerrarSesion cerrarSesion;

    public OrdenesCocinaViewModel() {
        ContenedorDependencias c = OrderEasyApp.getInstancia().getContenedor();
        ordenes = c.getObtenerOrdenesActivas().escuchar();
        cerrarSesion = c.getCerrarSesion();
    }

    public LiveData<Resultado<List<Orden>>> getOrdenes() { return ordenes; }

    public void salir() {
        cerrarSesion.ejecutar();
    }
}
