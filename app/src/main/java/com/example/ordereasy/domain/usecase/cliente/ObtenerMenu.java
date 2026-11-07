package com.example.ordereasy.domain.usecase.cliente;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.model.Categoria;
import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.data.repository.MenuRepository;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

import java.util.List;

/** Menú - Categorías, Menú - Productos y Detalle del producto. Todo en tiempo real. */
public class ObtenerMenu {

    private final MenuRepository menu;

    public ObtenerMenu(MenuRepository menu) {
        this.menu = menu;
    }

    /** Categorías en su orden, cada una con "N productos". */
    public LiveData<Resultado<List<Categoria>>> categorias() {
        return menu.escucharCategorias();
    }

    /**
     * Productos de la categoría por nombre. Incluye los agotados: la pantalla les pone la etiqueta
     * AGOTADO y oculta el botón "+".
     */
    public LiveData<Resultado<List<Producto>>> productosDe(String categoriaId) {
        return menu.escucharProductosDeCategoria(categoriaId);
    }

    public void producto(String productoId, ResultadoCallback<Producto> callback) {
        menu.obtenerProducto(productoId, callback);
    }
}
