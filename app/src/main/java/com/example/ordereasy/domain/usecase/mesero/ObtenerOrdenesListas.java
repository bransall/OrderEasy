package com.example.ordereasy.domain.usecase.mesero;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.repository.OrdenRepository;
import com.example.ordereasy.util.Formato;
import com.example.ordereasy.util.Resultado;

import java.util.List;

/**
 * Órdenes listas para entregar: estado LISTA, la que lleva más tiempo esperando primero,
 * en tiempo real. Cada tarjeta muestra "Lista hace 3 min".
 */
public class ObtenerOrdenesListas {

    private final OrdenRepository ordenes;

    public ObtenerOrdenesListas(OrdenRepository ordenes) {
        this.ordenes = ordenes;
    }

    public LiveData<Resultado<List<Orden>>> escuchar() {
        return ordenes.escucharListasParaEntregar();
    }

    /** "2 pedidos por entregar" */
    public static String textoContador(List<Orden> lista) {
        return Formato.pedidosPorEntregar(lista == null ? 0 : lista.size());
    }

    /** "Lista hace 3 min". La pantalla lo recalcula cada minuto. */
    public static String textoEspera(Orden orden, long ahoraMillis) {
        if (orden.getHoraLista() == null) {
            return "Lista hace un momento";
        }
        return "Lista " + Formato.haceMinutos(orden.getHoraLista().toDate(), ahoraMillis);
    }
}
