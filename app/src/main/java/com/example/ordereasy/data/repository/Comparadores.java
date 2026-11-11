package com.example.ordereasy.data.repository;

import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.model.Producto;
import com.example.ordereasy.data.model.Visita;
import com.google.firebase.Timestamp;

import java.util.Comparator;

/** Órdenes que se aplican en el teléfono a las listas que llegan de Firestore. */
public final class Comparadores {

    private Comparadores() {
    }

    /**
     * Más antigua primero. Una orden recién creada todavía no tiene hora del servidor (null)
     * mientras se confirma la escritura: se trata como la más reciente.
     */
    public static final Comparator<Orden> ORDEN_POR_CREACION =
            (a, b) -> {
                int c = compararHoras(a.getHoraCreacion(), b.getHoraCreacion());
                // Las órdenes de un mismo pedido (por tiempos) tienen la misma hora: va primero
                // el primer tiempo, que tiene el número más bajo.
                return c != 0 ? c : Long.compare(a.getNumero(), b.getNumero());
            };

    /** La que lleva más tiempo esperando al mesero primero. */
    public static final Comparator<Orden> ORDEN_POR_HORA_LISTA =
            (a, b) -> compararHoras(a.getHoraLista(), b.getHoraLista());

    /** La mesa que pidió la cuenta primero va arriba (Cuentas por cobrar). */
    public static final Comparator<Visita> VISITA_POR_HORA_CUENTA =
            (a, b) -> compararHoras(a.getHoraCuenta(), b.getHoraCuenta());

    public static final Comparator<Producto> PRODUCTO_POR_NOMBRE =
            (a, b) -> compararTexto(a.getNombre(), b.getNombre());

    /** Por categoría y luego por nombre (Gestión del menú). */
    public static final Comparator<Producto> PRODUCTO_POR_CATEGORIA =
            (a, b) -> {
                int c = compararTexto(a.getCategoriaNombre(), b.getCategoriaNombre());
                return c != 0 ? c : compararTexto(a.getNombre(), b.getNombre());
            };

    static int compararHoras(Timestamp a, Timestamp b) {
        if (a == null && b == null) {
            return 0;
        }
        if (a == null) {
            return 1;
        }
        if (b == null) {
            return -1;
        }
        return a.compareTo(b);
    }

    static int compararTexto(String a, String b) {
        if (a == null) {
            a = "";
        }
        if (b == null) {
            b = "";
        }
        return a.compareToIgnoreCase(b);
    }
}
