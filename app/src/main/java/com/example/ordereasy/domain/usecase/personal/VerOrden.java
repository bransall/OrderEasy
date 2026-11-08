package com.example.ordereasy.domain.usecase.personal;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.repository.OrdenRepository;
import com.example.ordereasy.util.Resultado;

/** Detalle de orden (cocina) y Detalle de entrega (mesero), en tiempo real. */
public class VerOrden {

    private final OrdenRepository ordenes;

    public VerOrden(OrdenRepository ordenes) {
        this.ordenes = ordenes;
    }

    /** Si la orden cambia en otro teléfono (otro cocinero la avanzó), la pantalla se actualiza sola. */
    public LiveData<Resultado<Orden>> escuchar(String ordenId) {
        return ordenes.escuchar(ordenId);
    }
}
