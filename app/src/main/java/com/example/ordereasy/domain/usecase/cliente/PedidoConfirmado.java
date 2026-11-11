package com.example.ordereasy.domain.usecase.cliente;

import com.example.ordereasy.data.model.Orden;

import java.util.Collections;
import java.util.List;

/** Resultado de ConfirmarPedido: una orden por tiempo de servicio. */
public class PedidoConfirmado {

    private final List<Orden> ordenes;
    private final boolean cambiaronPrecios;

    public PedidoConfirmado(List<Orden> ordenes, boolean cambiaronPrecios) {
        this.ordenes = ordenes == null ? Collections.emptyList() : ordenes;
        this.cambiaronPrecios = cambiaronPrecios;
    }

    /** Las órdenes creadas (#128 primer tiempo, #129 plato fuerte...), en el orden en que se sirven. */
    public List<Orden> getOrdenes() {
        return ordenes;
    }

    /** Suma de todas las órdenes del pedido. */
    public long getTotalCentavos() {
        long total = 0;
        for (Orden o : ordenes) {
            total += o.getTotalCentavos();
        }
        return total;
    }

    /**
     * True si algún precio cambió desde que el cliente lo agregó al carrito.
     * Las órdenes se cobran con el precio actual; la pantalla puede avisarlo.
     */
    public boolean isCambiaronPrecios() {
        return cambiaronPrecios;
    }
}
