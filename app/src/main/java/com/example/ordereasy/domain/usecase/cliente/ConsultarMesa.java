package com.example.ordereasy.domain.usecase.cliente;

import com.example.ordereasy.data.repository.AuthRepository;
import com.example.ordereasy.data.repository.MesaRepository;
import com.example.ordereasy.domain.reglas.DisponibilidadMesa;
import com.example.ordereasy.domain.reglas.ReglasMesa;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

/**
 * Registro de mesa: muestra "✓ Mesa disponible" o "✕ Mesa ocupada" mientras el cliente escribe
 * el número, antes de confirmar. Es solo informativo: la decisión final la toma RegistrarLlegada.
 */
public class ConsultarMesa {

    private final AuthRepository auth;
    private final MesaRepository mesas;

    public ConsultarMesa(AuthRepository auth, MesaRepository mesas) {
        this.auth = auth;
        this.mesas = mesas;
    }

    public void ejecutar(int numeroMesa, ResultadoCallback<DisponibilidadMesa> callback) {
        if (numeroMesa <= 0) {
            callback.alCompletar(Resultado.exito(DisponibilidadMesa.NO_EXISTE));
            return;
        }
        // Las reglas exigen una sesión (aunque sea anónima) para leer las mesas.
        auth.iniciarComoCliente(sesion -> {
            if (!sesion.esExito()) {
                callback.alCompletar(Resultado.error(sesion.getError()));
                return;
            }
            mesas.obtener(numeroMesa, r -> {
                if (!r.esExito()) {
                    callback.alCompletar(Resultado.error(r.getError()));
                    return;
                }
                callback.alCompletar(Resultado.exito(
                        ReglasMesa.evaluar(r.getDato(), System.currentTimeMillis())));
            });
        });
    }
}
