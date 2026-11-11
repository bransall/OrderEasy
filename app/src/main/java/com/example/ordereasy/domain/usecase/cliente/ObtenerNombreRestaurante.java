package com.example.ordereasy.domain.usecase.cliente;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.model.DatosRestaurante;
import com.example.ordereasy.data.repository.RestauranteRepository;
import com.example.ordereasy.util.Resultado;

/**
 * Nombre del restaurante para las pantallas del cliente ("Bienvenido a Pupusería La Ceiba").
 * Primero se muestra la copia del teléfono ({@link #guardado()}) y luego se actualiza con
 * {@link #escuchar()}, pasando cada dato por {@link #recordar} para mantener la copia al día.
 * Si el admin nunca lo configuró, el nombre es null y las pantallas usan sus textos genéricos.
 */
public class ObtenerNombreRestaurante {

    private final RestauranteRepository restaurante;

    public ObtenerNombreRestaurante(RestauranteRepository restaurante) {
        this.restaurante = restaurante;
    }

    public String guardado() {
        return restaurante.nombreGuardado();
    }

    public LiveData<Resultado<DatosRestaurante>> escuchar() {
        return restaurante.escuchar();
    }

    /** Guarda en el teléfono el nombre recibido y lo devuelve ya limpio (o null si no hay). */
    public String recordar(DatosRestaurante datos) {
        String nombre = limpiar(datos == null ? null : datos.getNombre());
        restaurante.recordarNombre(nombre);
        return nombre;
    }

    /** Sin espacios sobrantes; vacío cuenta como "sin nombre". */
    public static String limpiar(String nombre) {
        if (nombre == null) {
            return null;
        }
        String limpio = nombre.trim().replaceAll("\\s+", " ");
        return limpio.isEmpty() ? null : limpio;
    }
}
