package com.example.ordereasy.domain.usecase.admin;

import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.repository.OrdenRepository;
import com.example.ordereasy.data.repository.PaginaOrdenes;
import com.example.ordereasy.domain.usecase.personal.SesionDePersonal;
import com.example.ordereasy.util.Formato;
import com.example.ordereasy.util.Periodo;
import com.example.ordereasy.util.ResultadoCallback;

/**
 * Historial de órdenes con los filtros Hoy / Esta semana / Este mes, de la más reciente a la más
 * antigua, en páginas de 20 (la pantalla pide la siguiente al llegar al final de la lista).
 */
public class ObtenerHistorial {

    private final OrdenRepository ordenes;
    private final SesionDePersonal sesion;

    public ObtenerHistorial(OrdenRepository ordenes, SesionDePersonal sesion) {
        this.ordenes = ordenes;
        this.sesion = sesion;
    }

    /** Primera página del periodo elegido. */
    public void primeraPagina(Periodo periodo, ResultadoCallback<PaginaOrdenes> callback) {
        if (SoloAdmin.uidOAvisar(sesion, callback) == null) {
            return;
        }
        ordenes.obtenerHistorial(periodo.desde(System.currentTimeMillis()), null, callback);
    }

    /** Página siguiente; usar solo si {@code anterior.hayMas()}. */
    public void siguientePagina(PaginaOrdenes anterior, ResultadoCallback<PaginaOrdenes> callback) {
        if (SoloAdmin.uidOAvisar(sesion, callback) == null) {
            return;
        }
        ordenes.obtenerHistorial(null, anterior, callback);
    }

    /** "Hoy, 11:20 am" */
    public static String textoFecha(Orden orden, long ahoraMillis) {
        return orden.getHoraCreacion() == null ? ""
                : Formato.fechaHistorial(orden.getHoraCreacion().toDate(), ahoraMillis);
    }
}
