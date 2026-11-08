package com.example.ordereasy.domain.usecase.admin;

import com.example.ordereasy.data.repository.CargaInicialRepository;
import com.example.ordereasy.domain.usecase.personal.SesionDePersonal;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

/**
 * Botón "Cargar datos de ejemplo" del panel del admin, solo en la versión de desarrollo.
 * Crea las 4 categorías, 15 productos y 10 mesas con sus códigos, si la base está vacía.
 */
public class CargarDatosIniciales {

    private final CargaInicialRepository carga;
    private final SesionDePersonal sesion;
    private final boolean habilitada;

    /** @param habilitada true solo en la versión de desarrollo (debug) */
    public CargarDatosIniciales(CargaInicialRepository carga, SesionDePersonal sesion, boolean habilitada) {
        this.carga = carga;
        this.sesion = sesion;
        this.habilitada = habilitada;
    }

    /** La pantalla muestra el botón solo si es true. */
    public boolean estaHabilitada() {
        return habilitada;
    }

    public void ejecutar(ResultadoCallback<Void> callback) {
        if (!habilitada) {
            callback.alCompletar(Resultado.error(ErrorApp.SIN_PERMISO));
            return;
        }
        if (SoloAdmin.uidOAvisar(sesion, callback) == null) {
            return;
        }
        carga.hayDatos(hay -> {
            if (!hay.esExito()) {
                callback.alCompletar(Resultado.error(hay.getError()));
                return;
            }
            if (Boolean.TRUE.equals(hay.getDato())) {
                callback.alCompletar(Resultado.error(ErrorApp.DATOS_YA_CARGADOS));
                return;
            }
            carga.cargar(callback);
        });
    }
}
