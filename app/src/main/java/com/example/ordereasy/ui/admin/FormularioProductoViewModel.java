package com.example.ordereasy.ui.admin;

import android.net.Uri;

import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.ContenedorDependencias;
import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.R;
import com.example.ordereasy.data.model.Categoria;
import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.domain.usecase.admin.FormularioProducto;
import com.example.ordereasy.domain.usecase.admin.GestionarProductos;
import com.example.ordereasy.domain.usecase.cliente.ObtenerMenu;
import com.example.ordereasy.ui.comun.Evento;
import com.example.ordereasy.util.Resultado;

import java.util.List;

/** Estado de "Nuevo producto" / "Editar producto". */
public class FormularioProductoViewModel extends ViewModel {

    private final GestionarProductos gestionar;
    private final ObtenerMenu menu;
    private final LiveData<Resultado<List<Categoria>>> categorias;

    private final MutableLiveData<Producto> producto = new MutableLiveData<>();
    private final MutableLiveData<Uri> fotoNueva = new MutableLiveData<>();
    /** Texto del botón mientras trabaja (R.string.producto_subiendo / producto_guardando), o null. */
    private final MutableLiveData<Integer> trabajando = new MutableLiveData<>(null);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    /** true = guardado, false = eliminado. */
    private final MutableLiveData<Evento<Boolean>> terminado = new MutableLiveData<>();

    private String productoId;
    private boolean cargado;

    public FormularioProductoViewModel() {
        ContenedorDependencias c = OrderEasyApp.getInstancia().getContenedor();
        gestionar = c.getGestionarProductos();
        menu = c.getObtenerMenu();
        categorias = gestionar.categorias();
    }

    public LiveData<Resultado<List<Categoria>>> getCategorias() { return categorias; }
    public LiveData<Producto> getProducto() { return producto; }
    public LiveData<Uri> getFotoNueva() { return fotoNueva; }
    public LiveData<Integer> getTrabajando() { return trabajando; }
    public LiveData<String> getError() { return error; }
    public LiveData<Evento<Boolean>> getTerminado() { return terminado; }

    public boolean esEdicion() { return productoId != null; }

    /** Solo la primera vez: en modo edición lee el producto para rellenar el formulario. */
    public void iniciar(String id) {
        if (cargado) {
            return;
        }
        cargado = true;
        productoId = id;
        if (id == null) {
            return;
        }
        menu.producto(id, r -> {
            if (r.esExito() && r.getDato() != null) {
                producto.setValue(r.getDato());
            } else {
                error.setValue(r.getMensaje());
            }
        });
    }

    public void elegirFoto(Uri uri) {
        if (uri != null) {
            fotoNueva.setValue(uri);
        }
    }

    public void guardar(FormularioProducto form) {
        if (trabajando.getValue() != null) {
            return;
        }
        form.id = productoId;
        Uri foto = fotoNueva.getValue();
        @StringRes int texto = foto != null ? R.string.producto_subiendo : R.string.producto_guardando;
        trabajando.setValue(texto);
        error.setValue(null);
        gestionar.guardar(form, foto, r -> {
            trabajando.setValue(null);
            if (r.esExito()) {
                terminado.setValue(new Evento<>(true));
            } else {
                error.setValue(r.getMensaje());
            }
        });
    }

    public void eliminar() {
        if (productoId == null || trabajando.getValue() != null) {
            return;
        }
        trabajando.setValue(R.string.producto_guardando);
        error.setValue(null);
        gestionar.eliminar(productoId, r -> {
            trabajando.setValue(null);
            if (r.esExito()) {
                terminado.setValue(new Evento<>(false));
            } else {
                error.setValue(r.getMensaje());
            }
        });
    }
}
