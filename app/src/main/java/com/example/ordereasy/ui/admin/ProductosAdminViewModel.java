package com.example.ordereasy.ui.admin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.domain.usecase.admin.GestionarProductos;
import com.example.ordereasy.ui.comun.Evento;
import com.example.ordereasy.util.Resultado;

import java.util.List;

/** Estado de "Gestión del menú": todos los productos en tiempo real. */
public class ProductosAdminViewModel extends ViewModel {

    private final GestionarProductos gestionar;
    private final LiveData<Resultado<List<Producto>>> productos;
    private final MutableLiveData<Evento<String>> mensaje = new MutableLiveData<>();

    public ProductosAdminViewModel() {
        gestionar = OrderEasyApp.getInstancia().getContenedor().getGestionarProductos();
        productos = gestionar.productos();
    }

    public LiveData<Resultado<List<Producto>>> getProductos() { return productos; }
    public LiveData<Evento<String>> getMensaje() { return mensaje; }

    /**
     * Toque en la etiqueta Disponible / Agotado. La lista se actualiza sola al guardarse.
     *
     * @param textoExito mensaje ya armado por la pantalla ("X ahora está Agotado")
     */
    public void cambiarDisponibilidad(Producto producto, String textoExito) {
        gestionar.cambiarDisponibilidad(producto.getId(), !producto.isDisponible(), r ->
                mensaje.setValue(new Evento<>(r.esExito() ? textoExito : r.getMensaje())));
    }
}
