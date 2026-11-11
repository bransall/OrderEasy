package com.example.ordereasy.domain.usecase.admin;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.enums.EstadoVisita;
import com.example.ordereasy.data.model.Mesa;
import com.example.ordereasy.data.repository.MesaRepository;
import com.example.ordereasy.data.repository.OrdenRepository;
import com.example.ordereasy.data.repository.VisitaRepository;
import com.example.ordereasy.domain.reglas.ValidacionAdmin;
import com.example.ordereasy.domain.usecase.personal.SesionDePersonal;
import com.example.ordereasy.util.ContenidoQr;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.GeneradorCodigo;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

import java.util.List;

/**
 * Gestión de mesas: crear (con su código secreto), ver el QR, regenerar el código, liberar y eliminar.
 * Para dibujar el QR, la pantalla pasa el texto que devuelve {@link #contenidoQr} a GeneradorQr.
 */
public class GestionarMesas {

    private final MesaRepository mesas;
    private final VisitaRepository visitas;
    private final OrdenRepository ordenes;
    private final SesionDePersonal sesion;

    public GestionarMesas(MesaRepository mesas, VisitaRepository visitas, OrdenRepository ordenes,
                          SesionDePersonal sesion) {
        this.mesas = mesas;
        this.visitas = visitas;
        this.ordenes = ordenes;
        this.sesion = sesion;
    }

    /** Cuadrícula de mesas Libre / Ocupada, en tiempo real. */
    public LiveData<Resultado<List<Mesa>>> mesas() {
        return mesas.escucharTodas();
    }

    /** Número sugerido para el botón "+" (el mayor + 1). */
    public static int siguienteNumero(List<Mesa> lista) {
        int mayor = 0;
        if (lista != null) {
            for (Mesa mesa : lista) {
                mayor = Math.max(mayor, mesa.getNumero());
            }
        }
        return mayor + 1;
    }

    /** Crea la mesa con un código nuevo y devuelve el texto de su QR, listo para imprimir. */
    public void crear(int numero, ResultadoCallback<String> callback) {
        if (SoloAdmin.uidOAvisar(sesion, callback) == null
                || !SoloAdmin.validar(() -> ValidacionAdmin.validarNumeroMesa(numero), callback)) {
            return;
        }
        String codigo = GeneradorCodigo.generar();
        mesas.crear(numero, codigo, r -> callback.alCompletar(r.esExito()
                ? Resultado.exito(ContenidoQr.generar(numero, codigo))
                : Resultado.error(r.getError(), r.getDetalle())));
    }

    /** Texto del QR de una mesa ("Ver QR"). */
    public void contenidoQr(int numero, ResultadoCallback<String> callback) {
        if (SoloAdmin.uidOAvisar(sesion, callback) == null) {
            return;
        }
        mesas.obtenerCodigo(numero, r -> {
            if (!r.esExito()) {
                callback.alCompletar(Resultado.error(r.getError()));
            } else if (r.getDato() == null || r.getDato().getCodigo() == null) {
                callback.alCompletar(Resultado.error(ErrorApp.MESA_INEXISTENTE));
            } else {
                callback.alCompletar(Resultado.exito(ContenidoQr.generar(numero, r.getDato().getCodigo())));
            }
        });
    }

    /** "Regenerar código": el QR impreso deja de servir y hay que imprimir el nuevo. */
    public void regenerarCodigo(int numero, ResultadoCallback<String> callback) {
        if (SoloAdmin.uidOAvisar(sesion, callback) == null) {
            return;
        }
        String codigo = GeneradorCodigo.generar();
        mesas.cambiarCodigo(numero, codigo, r -> callback.alCompletar(r.esExito()
                ? Resultado.exito(ContenidoQr.generar(numero, codigo))
                : Resultado.error(r.getError())));
    }

    /**
     * "Liberar mesa": termina la visita en nombre del cliente, con las mismas reglas que
     * "Terminar visita" (cancela lo RECIBIDO; si algo se está cocinando o está listo, no se libera;
     * si ya se le entregó algo, hay que cobrar con "Cobrar cuenta").
     */
    public void liberar(int numero, ResultadoCallback<Void> callback) {
        if (SoloAdmin.uidOAvisar(sesion, callback) == null) {
            return;
        }
        mesas.obtener(numero, leida -> {
            if (!leida.esExito()) {
                callback.alCompletar(Resultado.error(leida.getError()));
                return;
            }
            Mesa mesa = leida.getDato();
            if (mesa == null) {
                callback.alCompletar(Resultado.error(ErrorApp.MESA_INEXISTENTE));
                return;
            }
            if (mesa.estaLibre()) {
                callback.alCompletar(Resultado.exito(null));
                return;
            }
            String visitaId = mesa.getVisitaActivaId();
            if (visitaId == null) {
                visitas.liberarMesaSinVisita(numero, null, callback);
                return;
            }
            terminarVisita(numero, visitaId, callback);
        });
    }

    private void terminarVisita(int numero, String visitaId, ResultadoCallback<Void> callback) {
        ordenes.obtenerIdsDeVisitaComoPersonal(visitaId, ids -> {
            if (!ids.esExito()) {
                callback.alCompletar(Resultado.error(ids.getError()));
                return;
            }
            visitas.terminar(visitaId, null, ids.getDato(), (Resultado<EstadoVisita> r) -> {
                if (r.esExito()) {
                    callback.alCompletar(Resultado.exito(null));
                } else if (r.getError() == ErrorApp.VISITA_NO_TERMINABLE) {
                    callback.alCompletar(Resultado.error(ErrorApp.MESA_CON_PEDIDOS_EN_CURSO));
                } else if (r.getError() == ErrorApp.VISITA_CON_CONSUMO) {
                    callback.alCompletar(Resultado.error(ErrorApp.MESA_CON_CONSUMO));
                } else if (r.getError() == ErrorApp.VISITA_NO_ACTIVA) {
                    // La visita ya no existe: se libera la mesa directamente.
                    visitas.liberarMesaSinVisita(numero, visitaId, callback);
                } else {
                    callback.alCompletar(Resultado.error(r.getError(), r.getDetalle()));
                }
            });
        });
    }

    /** Elimina la mesa y su código. Solo si está libre. */
    public void eliminar(int numero, ResultadoCallback<Void> callback) {
        if (SoloAdmin.uidOAvisar(sesion, callback) == null) {
            return;
        }
        mesas.eliminar(numero, callback);
    }
}
