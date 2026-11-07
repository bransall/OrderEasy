package com.example.ordereasy.data.repository;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.model.Categoria;
import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.data.remote.ConsultaLiveData;
import com.example.ordereasy.data.remote.MenuRemote;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

import java.util.List;

/**
 * Categorías y productos. Firestore guarda una copia en el teléfono, así que el menú
 * carga rápido y se puede ver aunque la conexión falle por momentos.
 */
public class MenuRepository {

    private final MenuRemote remote;

    public MenuRepository(MenuRemote remote) {
        this.remote = remote;
    }

    MenuRemote remote() {
        return remote;
    }

    /** Categorías en su orden, con su cantidad de productos (Menú - Categorías). */
    public LiveData<Resultado<List<Categoria>>> escucharCategorias() {
        return new ConsultaLiveData<>(remote.categorias(), Categoria.class);
    }

    /** Productos de una categoría por nombre, incluidos los agotados (Menú - Productos). */
    public LiveData<Resultado<List<Producto>>> escucharProductosDeCategoria(String categoriaId) {
        return new ConsultaLiveData<>(remote.productosDeCategoria(categoriaId), Producto.class,
                Comparadores.PRODUCTO_POR_NOMBRE);
    }

    /** Todos los productos por categoría y nombre (Gestión del menú). */
    public LiveData<Resultado<List<Producto>>> escucharTodosLosProductos() {
        return new ConsultaLiveData<>(remote.todosLosProductos(), Producto.class,
                Comparadores.PRODUCTO_POR_CATEGORIA);
    }

    /** Devuelve el producto, o éxito con null si no existe (Detalle del producto). */
    public void obtenerProducto(String id, ResultadoCallback<Producto> callback) {
        Tareas.entregar(remote.obtenerProducto(id),
                doc -> doc.exists() ? doc.toObject(Producto.class) : null, callback);
    }
}
