package com.example.ordereasy.ui.cliente;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.ContenedorDependencias;
import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.data.repository.CarritoRepository;
import com.example.ordereasy.domain.usecase.cliente.ObtenerMenu;
import com.example.ordereasy.ui.comun.Evento;
import com.example.ordereasy.util.Constantes;
import com.example.ordereasy.util.ErrorApp;

/** Estado de "Detalle del producto": el producto, la cantidad elegida y el resultado de agregar. */
public class DetalleProductoViewModel extends ViewModel {

    private final ObtenerMenu menu;
    private final CarritoRepository carrito;

    private final MutableLiveData<Producto> producto = new MutableLiveData<>();
    private final MutableLiveData<Integer> cantidad = new MutableLiveData<>(1);
    private final MutableLiveData<Evento<String>> error = new MutableLiveData<>();
    private final MutableLiveData<Evento<Boolean>> agregado = new MutableLiveData<>();
    private boolean cargado;

    public DetalleProductoViewModel() {
        ContenedorDependencias c = OrderEasyApp.getInstancia().getContenedor();
        menu = c.getObtenerMenu();
        carrito = c.getCarritoRepository();
    }

    public LiveData<Producto> getProducto() { return producto; }
    public LiveData<Integer> getCantidad() { return cantidad; }
    public LiveData<Evento<String>> getError() { return error; }
    public LiveData<Evento<Boolean>> getAgregado() { return agregado; }

    public void cargar(String productoId) {
        if (cargado) {
            return;
        }
        cargado = true;
        menu.producto(productoId, r -> {
            if (r.esExito() && r.getDato() != null) {
                producto.setValue(r.getDato());
            } else {
                // Si el producto ya no existe, se avisa como agotado.
                error.setValue(new Evento<>(r.esExito() ? ErrorApp.PRODUCTO_AGOTADO.getMensaje() : r.getMensaje()));
            }
        });
    }

    public void sumar() {
        int actual = cantidad.getValue() == null ? 1 : cantidad.getValue();
        cantidad.setValue(Math.min(actual + 1, Constantes.MAX_CANTIDAD_POR_PRODUCTO));
    }

    public void restar() {
        int actual = cantidad.getValue() == null ? 1 : cantidad.getValue();
        cantidad.setValue(Math.max(actual - 1, 1));
    }

    public void agregar() {
        Producto p = producto.getValue();
        Integer n = cantidad.getValue();
        if (p == null || n == null) {
            return;
        }
        carrito.agregar(p, n, r -> {
            if (r.esExito()) {
                agregado.setValue(new Evento<>(true));
            } else {
                error.setValue(new Evento<>(r.getMensaje()));
            }
        });
    }
}
