package com.example.ordereasy.ui.comun;

import android.view.View;
import android.widget.TextView;

import androidx.lifecycle.LifecycleOwner;

import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.R;
import com.example.ordereasy.domain.usecase.cliente.ObtenerNombreRestaurante;

/**
 * Muestra el nombre del restaurante en una pantalla: entrega primero la copia del teléfono (al
 * instante) y después cada cambio que llegue de Firestore. Si no hay nombre configurado, entrega
 * null y la pantalla usa su texto genérico.
 */
public final class NombreRestaurante {

    public interface AlCambiar {
        /** @param nombre el nombre del restaurante, o null si el admin no lo ha configurado */
        void nombre(String nombre);
    }

    private NombreRestaurante() {
    }

    /**
     * "Pupusería La Ceiba · Mesa 4" (o solo "Mesa 4" sin nombre) en el texto indicado.
     * Si el cliente no tiene visita, oculta el texto.
     */
    public static void mostrarConMesa(LifecycleOwner pantalla, TextView texto) {
        int mesa = OrderEasyApp.getInstancia().getContenedor().getSeguirOrdenes().mesaNumero();
        if (mesa <= 0) {
            texto.setVisibility(View.GONE);
            return;
        }
        texto.setVisibility(View.VISIBLE);
        observar(pantalla, nombre -> texto.setText(nombre == null
                ? texto.getContext().getString(R.string.mesa_numero, mesa)
                : texto.getContext().getString(R.string.restaurante_mesa, nombre, mesa)));
    }

    public static void observar(LifecycleOwner pantalla, AlCambiar alCambiar) {
        ObtenerNombreRestaurante obtener = OrderEasyApp.getInstancia().getContenedor().getObtenerNombreRestaurante();
        alCambiar.nombre(obtener.guardado());
        obtener.escuchar().observe(pantalla, r -> {
            // Sin conexión o con error se queda con la copia del teléfono.
            if (r.esExito()) {
                alCambiar.nombre(obtener.recordar(r.getDato()));
            }
        });
    }
}
