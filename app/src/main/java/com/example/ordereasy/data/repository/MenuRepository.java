package com.example.ordereasy.data.repository;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.model.Categoria;
import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.data.remote.ConsultaLiveData;
import com.example.ordereasy.data.remote.MenuRemote;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.ErrorNegocioException;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Categorías y productos. Firestore guarda una copia en el teléfono, así que el menú
 * carga rápido y se puede ver aunque la conexión falle por momentos.
 */
public class MenuRepository {

    private final MenuRemote remote;

    public MenuRepository(MenuRemote remote) {
        this.remote = remote;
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

    // ---------- Escrituras del admin (Gestión del menú) ----------

    /**
     * Crea el producto y suma 1 al contador de su categoría, en una transacción.
     * Copia el nombre de la categoría en el producto ("Platos fuertes · $6.25").
     */
    public void crearProducto(Producto datos, ResultadoCallback<Producto> callback) {
        DocumentReference productoRef = remote.nuevoProducto();
        DocumentReference categoriaRef = remote.categoria(datos.getCategoriaId());

        Task<Producto> tarea = remote.db().runTransaction(t -> {
            DocumentSnapshot categoria = t.get(categoriaRef);
            if (!categoria.exists()) {
                throw new ErrorNegocioException(ErrorApp.DATOS_INVALIDOS, "Categoría");
            }
            datos.setCategoriaNombre(categoria.getString("nombre"));
            t.set(productoRef, datos);
            t.update(categoriaRef, "cantidadProductos", FieldValue.increment(1));
            datos.setId(productoRef.getId());
            return datos;
        });
        Tareas.entregar(tarea, callback);
    }

    /**
     * Actualiza el producto. Si cambió de categoría, mueve el contador de una a otra.
     * Si {@code datos.getFotoUrl()} es null, conserva la foto que tenía.
     */
    public void actualizarProducto(String productoId, Producto datos, ResultadoCallback<Producto> callback) {
        DocumentReference productoRef = remote.producto(productoId);
        DocumentReference nuevaCategoriaRef = remote.categoria(datos.getCategoriaId());

        Task<Producto> tarea = remote.db().runTransaction(t -> {
            DocumentSnapshot actualDoc = t.get(productoRef);
            if (!actualDoc.exists()) {
                throw new ErrorNegocioException(ErrorApp.DATOS_DESACTUALIZADOS);
            }
            Producto actual = actualDoc.toObject(Producto.class);
            DocumentSnapshot categoria = t.get(nuevaCategoriaRef);
            if (!categoria.exists()) {
                throw new ErrorNegocioException(ErrorApp.DATOS_INVALIDOS, "Categoría");
            }

            String fotoUrl = datos.getFotoUrl() != null ? datos.getFotoUrl() : actual.getFotoUrl();
            Map<String, Object> campos = new HashMap<>();
            campos.put("nombre", datos.getNombre());
            campos.put("descripcion", datos.getDescripcion());
            campos.put("precioCentavos", datos.getPrecioCentavos());
            campos.put("categoriaId", datos.getCategoriaId());
            campos.put("categoriaNombre", categoria.getString("nombre"));
            campos.put("disponible", datos.isDisponible());
            campos.put("fotoUrl", fotoUrl);
            t.update(productoRef, campos);

            String categoriaAnterior = actual.getCategoriaId();
            if (!datos.getCategoriaId().equals(categoriaAnterior)) {
                if (categoriaAnterior != null) {
                    t.update(remote.categoria(categoriaAnterior), "cantidadProductos", FieldValue.increment(-1));
                }
                t.update(nuevaCategoriaRef, "cantidadProductos", FieldValue.increment(1));
            }

            datos.setId(productoId);
            datos.setFotoUrl(fotoUrl);
            datos.setCategoriaNombre(categoria.getString("nombre"));
            return datos;
        });
        Tareas.entregar(tarea, callback);
    }

    /** Disponible / Agotado. Los clientes lo ven al momento en el menú. */
    public void cambiarDisponibilidad(String productoId, boolean disponible, ResultadoCallback<Void> callback) {
        Map<String, Object> campos = new HashMap<>();
        campos.put("disponible", disponible);
        Tareas.entregar(remote.producto(productoId).update(campos), callback);
    }

    /** Borra el producto y resta 1 al contador de su categoría, en una transacción. */
    public void eliminarProducto(String productoId, ResultadoCallback<Void> callback) {
        DocumentReference productoRef = remote.producto(productoId);

        Task<Void> tarea = remote.db().runTransaction(t -> {
            DocumentSnapshot doc = t.get(productoRef);
            if (!doc.exists()) {
                return null;
            }
            String categoriaId = doc.getString("categoriaId");
            t.delete(productoRef);
            if (categoriaId != null) {
                t.update(remote.categoria(categoriaId), "cantidadProductos", FieldValue.increment(-1));
            }
            return null;
        });
        Tareas.entregar(tarea, callback);
    }
}
