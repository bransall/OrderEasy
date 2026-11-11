package com.example.ordereasy.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ordereasy.data.local.CarritoDao;
import com.example.ordereasy.data.local.CarritoItemEntity;
import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.util.Constantes;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;

/**
 * Carrito del cliente, guardado en Room.
 * Las pantallas observan {@link #getItems()}; cada cambio recarga la lista y la vuelve a publicar.
 */
public class CarritoRepository {

    private final CarritoDao dao;
    private final Executor disco;
    private final Executor principal;
    private final MutableLiveData<List<CarritoItemEntity>> items =
            new MutableLiveData<>(Collections.emptyList());

    public CarritoRepository(CarritoDao dao, Executor disco, Executor principal) {
        this.dao = dao;
        this.disco = disco;
        this.principal = principal;
        disco.execute(this::recargar);
    }

    /** Contenido del carrito en el orden en que se agregó. */
    public LiveData<List<CarritoItemEntity>> getItems() {
        return items;
    }

    /** Agrega unidades de un producto. Si ya estaba, suma la cantidad (hasta el máximo permitido). */
    public void agregar(Producto producto, int cantidad, ResultadoCallback<Void> callback) {
        if (producto == null || producto.getId() == null || cantidad < 1) {
            entregar(callback, Resultado.error(ErrorApp.DATOS_INVALIDOS));
            return;
        }
        if (!producto.isDisponible()) {
            entregar(callback, Resultado.error(ErrorApp.PRODUCTO_AGOTADO, producto.getNombre()));
            return;
        }
        disco.execute(() -> {
            CarritoItemEntity existente = dao.obtener(producto.getId());
            int actual = existente == null ? 0 : existente.cantidad;
            long agregadoEn = existente == null ? System.currentTimeMillis() : existente.agregadoEn;
            dao.guardar(new CarritoItemEntity(producto.getId(), producto.getNombre(),
                    producto.getPrecioCentavos(), calcularNuevaCantidad(actual, cantidad),
                    producto.getFotoUrl(), agregadoEn, producto.getCategoriaId(), producto.getCategoriaNombre()));
            recargar();
            entregar(callback, Resultado.exito(null));
        });
    }

    /** Cambia la cantidad de una línea. Con 0 o menos, la quita. */
    public void cambiarCantidad(String productoId, int cantidad, ResultadoCallback<Void> callback) {
        disco.execute(() -> {
            if (cantidad <= 0) {
                dao.eliminar(productoId);
            } else {
                dao.actualizarCantidad(productoId, Math.min(cantidad, Constantes.MAX_CANTIDAD_POR_PRODUCTO));
            }
            recargar();
            entregar(callback, Resultado.exito(null));
        });
    }

    public void quitar(String productoId, ResultadoCallback<Void> callback) {
        disco.execute(() -> {
            dao.eliminar(productoId);
            recargar();
            entregar(callback, Resultado.exito(null));
        });
    }

    /** Se llama al confirmar el pedido o al terminar la visita. */
    public void vaciar(ResultadoCallback<Void> callback) {
        disco.execute(() -> {
            dao.vaciar();
            recargar();
            entregar(callback, Resultado.exito(null));
        });
    }

    /** Lee el carrito directamente de Room (lo usará ConfirmarPedido). */
    public void obtenerItems(ResultadoCallback<List<CarritoItemEntity>> callback) {
        disco.execute(() -> entregar(callback, Resultado.exito(dao.obtenerTodos())));
    }

    // ---------- Cálculos (sin Android, se prueban con pruebas unitarias) ----------

    public static int calcularNuevaCantidad(int actual, int agregar) {
        return Math.min(actual + agregar, Constantes.MAX_CANTIDAD_POR_PRODUCTO);
    }

    public static long calcularTotal(List<CarritoItemEntity> lista) {
        long total = 0;
        if (lista != null) {
            for (CarritoItemEntity item : lista) {
                total += item.subtotalCentavos();
            }
        }
        return total;
    }

    /** Unidades totales, para el contador del ícono del carrito. */
    public static int contarUnidades(List<CarritoItemEntity> lista) {
        int unidades = 0;
        if (lista != null) {
            for (CarritoItemEntity item : lista) {
                unidades += item.cantidad;
            }
        }
        return unidades;
    }

    // ---------- Internos ----------

    /** Debe llamarse desde el ejecutor de disco. */
    private void recargar() {
        items.postValue(dao.obtenerTodos());
    }

    private <T> void entregar(ResultadoCallback<T> callback, Resultado<T> resultado) {
        if (callback != null) {
            principal.execute(() -> callback.alCompletar(resultado));
        }
    }
}
