package com.example.ordereasy.domain.usecase.cliente;

import com.example.ordereasy.data.model.Orden;

/** Resultado de ConfirmarPedido. */
public class PedidoConfirmado {

    private final Orden orden;
    private final boolean cambiaronPrecios;

    public PedidoConfirmado(Orden orden, boolean cambiaronPrecios) {
        this.orden = orden;
        this.cambiaronPrecios = cambiaronPrecios;
    }

    /** La orden creada, con su número (#128) y el total cobrado. */
    public Orden getOrden() {
        return orden;
    }

    /**
     * True si algún precio cambió desde que el cliente lo agregó al carrito.
     * La orden se cobra con el precio actual; la pantalla puede avisarlo.
     */
    public boolean isCambiaronPrecios() {
        return cambiaronPrecios;
    }
}
