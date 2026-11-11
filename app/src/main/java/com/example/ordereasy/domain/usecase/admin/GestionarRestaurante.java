package com.example.ordereasy.domain.usecase.admin;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.model.DatosRestaurante;
import com.example.ordereasy.data.repository.RestauranteRepository;
import com.example.ordereasy.domain.reglas.ValidacionAdmin;
import com.example.ordereasy.domain.usecase.cliente.ObtenerNombreRestaurante;
import com.example.ordereasy.domain.usecase.personal.SesionDePersonal;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

/** "Datos del restaurante" del admin: el nombre que el cliente ve en la app. */
public class GestionarRestaurante {

    private final RestauranteRepository restaurante;
    private final SesionDePersonal sesion;

    public GestionarRestaurante(RestauranteRepository restaurante, SesionDePersonal sesion) {
        this.restaurante = restaurante;
        this.sesion = sesion;
    }

    public String nombreGuardado() {
        return restaurante.nombreGuardado();
    }

    public LiveData<Resultado<DatosRestaurante>> escuchar() {
        return restaurante.escuchar();
    }

    /** Valida (2 a 60 caracteres) y guarda el nombre limpio. Devuelve el nombre guardado. */
    public void guardar(String nombre, ResultadoCallback<String> callback) {
        if (SoloAdmin.uidOAvisar(sesion, callback) == null
                || !SoloAdmin.validar(() -> ValidacionAdmin.validarNombreRestaurante(nombre), callback)) {
            return;
        }
        String limpio = ObtenerNombreRestaurante.limpiar(nombre);
        restaurante.guardarNombre(limpio, r -> callback.alCompletar(r.esExito()
                ? Resultado.exito(limpio) : Resultado.error(r.getError(), r.getDetalle())));
    }
}
