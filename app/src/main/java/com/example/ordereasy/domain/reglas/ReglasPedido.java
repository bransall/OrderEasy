package com.example.ordereasy.domain.reglas;

import com.example.ordereasy.data.model.ItemOrden;
import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.util.Constantes;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.ErrorNegocioException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Reglas para convertir el carrito en una orden. Se aplican dentro de la transacción de ConfirmarPedido. */
public final class ReglasPedido {

    private ReglasPedido() {
    }

    /**
     * Arma las líneas de la orden con el nombre y el precio ACTUALES de cada producto.
     *
     * @param lineas    lo que el cliente tiene en su carrito
     * @param productos productos leídos de Firestore en la transacción, por ID (valor null si no existe)
     * @throws ErrorNegocioException CARRITO_VACIO, DATOS_INVALIDOS o PRODUCTO_AGOTADO (con el nombre)
     */
    public static List<ItemOrden> construirItems(List<LineaPedido> lineas, Map<String, Producto> productos) {
        if (lineas == null || lineas.isEmpty()) {
            throw new ErrorNegocioException(ErrorApp.CARRITO_VACIO);
        }
        List<ItemOrden> items = new ArrayList<>();
        for (LineaPedido linea : lineas) {
            if (linea.getCantidad() < 1 || linea.getCantidad() > Constantes.MAX_CANTIDAD_POR_PRODUCTO) {
                throw new ErrorNegocioException(ErrorApp.DATOS_INVALIDOS, linea.getNombreEnCarrito());
            }
            Producto producto = productos.get(linea.getProductoId());
            if (producto == null) {
                throw new ErrorNegocioException(ErrorApp.PRODUCTO_AGOTADO, linea.getNombreEnCarrito());
            }
            if (!producto.isDisponible()) {
                throw new ErrorNegocioException(ErrorApp.PRODUCTO_AGOTADO, producto.getNombre());
            }
            ItemOrden item = new ItemOrden(linea.getProductoId(), producto.getNombre(),
                    producto.getPrecioCentavos(), linea.getCantidad());
            item.setCategoriaId(producto.getCategoriaId());
            item.setCategoriaNombre(producto.getCategoriaNombre());
            items.add(item);
        }
        return items;
    }
}
