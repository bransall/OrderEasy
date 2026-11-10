package com.example.ordereasy.domain.usecase.cocina;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.enums.EstadoOrden;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.repository.OrdenRepository;
import com.example.ordereasy.util.Formato;
import com.example.ordereasy.util.Resultado;

import java.util.Date;
import java.util.List;

/**
 * Órdenes activas: RECIBIDAS y COCINANDO, de la más antigua a la más reciente, en tiempo real.
 * Cada tarjeta muestra mesa, hora, resumen de productos, badge y "Listo en ~10 min".
 */
public class ObtenerOrdenesActivas {

    private final OrdenRepository ordenes;

    public ObtenerOrdenesActivas(OrdenRepository ordenes) {
        this.ordenes = ordenes;
    }

    public LiveData<Resultado<List<Orden>>> escuchar() {
        return ordenes.escucharPendientesDeCocina();
    }

    /** "4 pedidos pendientes" */
    public static String textoContador(List<Orden> lista) {
        return Formato.pedidosPendientes(lista == null ? 0 : lista.size());
    }

    /** True si la orden está COCINANDO y ya pasó su tiempo estimado (se resalta en rojo). */
    public static boolean estaAtrasada(Orden orden, long ahoraMillis) {
        return orden.getEstado() == EstadoOrden.COCINANDO
                && orden.getMinutosEstimados() != null && orden.getHoraInicioPreparacion() != null
                && Formato.estaAtrasada(orden.getHoraInicioPreparacion().toDate(), orden.getMinutosEstimados(), ahoraMillis);
    }

    /**
     * "Listo en ~10 min" / "Atrasada +3 min" para las órdenes COCINANDO; vacío para las RECIBIDAS.
     * La pantalla lo recalcula cada minuto.
     */
    public static String textoTiempo(Orden orden, long ahoraMillis) {
        if (orden.getMinutosEstimados() == null || orden.getHoraInicioPreparacion() == null) {
            return "";
        }
        Date inicio = orden.getHoraInicioPreparacion().toDate();
        return Formato.textoTiempoRestante(inicio, orden.getMinutosEstimados(), ahoraMillis);
    }
}
