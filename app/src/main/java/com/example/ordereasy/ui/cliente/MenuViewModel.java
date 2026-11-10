package com.example.ordereasy.ui.cliente;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.ContenedorDependencias;
import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.data.model.Categoria;
import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.data.repository.CarritoRepository;
import com.example.ordereasy.domain.usecase.cliente.ObtenerMenu;
import com.example.ordereasy.ui.comun.Evento;
import com.example.ordereasy.util.Resultado;

import java.util.List;

/** Estado de las pantallas del menú (categorías y productos de una categoría). */
public class MenuViewModel extends ViewModel {

    private final ObtenerMenu menu;
    private final CarritoRepository carrito;
    private final MediatorLiveData<Integer> unidadesEnCarrito = new MediatorLiveData<>();
    private final MutableLiveData<Evento<String>> mensaje = new MutableLiveData<>();
    private LiveData<Resultado<List<Producto>>> productos;

    public MenuViewModel() {
        ContenedorDependencias c = OrderEasyApp.getInstancia().getContenedor();
        menu = c.getObtenerMenu();
        carrito = c.getCarritoRepository();
        unidadesEnCarrito.addSource(carrito.getItems(),
                items -> unidadesEnCarrito.setValue(CarritoRepository.contarUnidades(items)));
    }

    public LiveData<Resultado<List<Categoria>>> categorias() {
        return menu.categorias();
    }

    /** Productos de una categoría; se crea una sola vez aunque la pantalla gire. */
    public LiveData<Resultado<List<Producto>>> productos(String categoriaId) {
        if (productos == null) {
            productos = menu.productosDe(categoriaId);
        }
        return productos;
    }

    public LiveData<Integer> getUnidadesEnCarrito() { return unidadesEnCarrito; }
    public LiveData<Evento<String>> getMensaje() { return mensaje; }

    /** Botón "+" de la lista: agrega una unidad. */
    public void agregarUno(Producto producto, String textoAgregado) {
        carrito.agregar(producto, 1, r -> mensaje.setValue(new Evento<>(r.esExito() ? textoAgregado : r.getMensaje())));
    }
}
