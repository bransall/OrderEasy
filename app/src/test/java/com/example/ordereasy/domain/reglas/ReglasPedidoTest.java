package com.example.ordereasy.domain.reglas;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import com.example.ordereasy.data.model.ItemOrden;
import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.ErrorNegocioException;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReglasPedidoTest {

    private static Producto producto(String id, String nombre, long precio, boolean disponible) {
        Producto p = new Producto();
        p.setId(id);
        p.setNombre(nombre);
        p.setPrecioCentavos(precio);
        p.setDisponible(disponible);
        return p;
    }

    private static void esperarError(ErrorApp esperado, String detalle, Runnable accion) {
        try {
            accion.run();
            fail("Se esperaba " + esperado);
        } catch (ErrorNegocioException e) {
            assertEquals(esperado, e.getError());
            assertEquals(detalle, e.getDetalle());
        }
    }

    @Test
    public void usaElNombreYPrecioActuales() {
        Map<String, Producto> productos = new HashMap<>();
        productos.put("p1", producto("p1", "Casamiento con carne asada", 650, true)); // subió de 6.25 a 6.50
        List<ItemOrden> items = ReglasPedido.construirItems(
                Collections.singletonList(new LineaPedido("p1", 2, "Casamiento")), productos);
        assertEquals(1, items.size());
        assertEquals("Casamiento con carne asada", items.get(0).getNombre());
        assertEquals(650, items.get(0).getPrecioCentavos());
        assertEquals(1300, items.get(0).getSubtotalCentavos());
    }

    @Test
    public void rechazaProductoAgotadoIndicandoCual() {
        Map<String, Producto> productos = new HashMap<>();
        productos.put("p1", producto("p1", "Horchata", 150, true));
        productos.put("p2", producto("p2", "Sopa de gallina india", 700, false));
        esperarError(ErrorApp.PRODUCTO_AGOTADO, "Sopa de gallina india", () -> ReglasPedido.construirItems(
                Arrays.asList(new LineaPedido("p1", 1, "Horchata"), new LineaPedido("p2", 1, "Sopa")), productos));
    }

    @Test
    public void rechazaProductoBorrado() {
        Map<String, Producto> productos = new HashMap<>();
        productos.put("p9", null);
        esperarError(ErrorApp.PRODUCTO_AGOTADO, "Tamales", () -> ReglasPedido.construirItems(
                Collections.singletonList(new LineaPedido("p9", 1, "Tamales")), productos));
    }

    @Test
    public void rechazaCarritoVacioYCantidadesInvalidas() {
        esperarError(ErrorApp.CARRITO_VACIO, null,
                () -> ReglasPedido.construirItems(Collections.emptyList(), new HashMap<>()));
        Map<String, Producto> productos = new HashMap<>();
        productos.put("p1", producto("p1", "Horchata", 150, true));
        esperarError(ErrorApp.DATOS_INVALIDOS, "Horchata", () -> ReglasPedido.construirItems(
                Collections.singletonList(new LineaPedido("p1", 0, "Horchata")), productos));
    }
}
