package com.example.ordereasy.ui.cliente;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.ContenedorDependencias;
import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.data.local.CarritoItemEntity;
import com.example.ordereasy.data.repository.CarritoRepository;
import com.example.ordereasy.domain.usecase.cliente.ConfirmarPedido;
import com.example.ordereasy.domain.usecase.cliente.PedidoConfirmado;
import com.example.ordereasy.ui.comun.Evento;

import java.util.List;

/** Estado de "Carrito y Confirmación". */
public class CarritoViewModel extends ViewModel {

    private final CarritoRepository carrito;
    private final ConfirmarPedido confirmarPedido;

    private final MutableLiveData<Boolean> confirmando = new MutableLiveData<>(false);
    /** "¿Cuándo quieres tus bebidas?": por defecto, antes de la comida. */
    private final MutableLiveData<Boolean> bebidasConLaComida = new MutableLiveData<>(false);
    private final MutableLiveData<Evento<String>> error = new MutableLiveData<>();
    private final MutableLiveData<Evento<PedidoConfirmado>> confirmado = new MutableLiveData<>();

    public CarritoViewModel() {
        ContenedorDependencias c = OrderEasyApp.getInstancia().getContenedor();
        carrito = c.getCarritoRepository();
        confirmarPedido = c.getConfirmarPedido();
    }

    public LiveData<List<CarritoItemEntity>> getItems() { return carrito.getItems(); }
    public LiveData<Boolean> getConfirmando() { return confirmando; }
    public LiveData<Boolean> getBebidasConLaComida() { return bebidasConLaComida; }

    public void elegirBebidasConLaComida(boolean conLaComida) {
        bebidasConLaComida.setValue(conLaComida);
    }
    public LiveData<Evento<String>> getError() { return error; }
    public LiveData<Evento<PedidoConfirmado>> getConfirmado() { return confirmado; }

    public void cambiarCantidad(CarritoItemEntity item, int nueva) {
        carrito.cambiarCantidad(item.productoId, nueva, null);
    }

    public void quitar(CarritoItemEntity item) {
        carrito.quitar(item.productoId, null);
    }

    public void confirmar() {
        if (Boolean.TRUE.equals(confirmando.getValue())) {
            return;
        }
        confirmando.setValue(true);
        confirmarPedido.ejecutar(Boolean.TRUE.equals(bebidasConLaComida.getValue()), r -> {
            confirmando.setValue(false);
            if (r.esExito()) {
                confirmado.setValue(new Evento<>(r.getDato()));
            } else {
                error.setValue(new Evento<>(r.getMensaje()));
            }
        });
    }
}
