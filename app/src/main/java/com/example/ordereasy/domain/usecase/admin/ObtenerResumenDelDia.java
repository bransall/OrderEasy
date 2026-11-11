package com.example.ordereasy.domain.usecase.admin;

import androidx.lifecycle.LiveData;

import com.example.ordereasy.data.enums.EstadoOrden;
import com.example.ordereasy.data.enums.EstadoVisita;
import com.example.ordereasy.data.enums.FormaPago;
import com.example.ordereasy.data.model.Mesa;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.model.Visita;
import com.example.ordereasy.data.repository.MesaRepository;
import com.example.ordereasy.data.repository.OrdenRepository;
import com.example.ordereasy.data.repository.VisitaRepository;
import com.example.ordereasy.session.SesionPersonal;
import com.example.ordereasy.util.Periodo;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

import java.util.Date;
import java.util.List;

/**
 * Panel principal: "Hola, Administrador", Órdenes hoy, Mesas ocupadas (5/10), Ingresos hoy y lo
 * cobrado por forma de pago. Todo llega en tiempo real: las órdenes y las visitas cobradas del día
 * se escuchan y los totales se calculan en el teléfono con {@link #calcular}.
 */
public class ObtenerResumenDelDia {

    private final OrdenRepository ordenes;
    private final MesaRepository mesas;
    private final VisitaRepository visitas;
    private final SesionPersonal sesion;

    public ObtenerResumenDelDia(OrdenRepository ordenes, MesaRepository mesas, VisitaRepository visitas,
                                SesionPersonal sesion) {
        this.ordenes = ordenes;
        this.mesas = mesas;
        this.visitas = visitas;
        this.sesion = sesion;
    }

    /** "Hola, Administrador" */
    public String saludo() {
        String nombre = sesion.getNombre();
        return "Hola, " + (nombre == null || nombre.trim().isEmpty() ? "Administrador" : nombre.trim());
    }

    public LiveData<Resultado<List<Mesa>>> mesas() {
        return mesas.escucharTodas();
    }

    /** Órdenes creadas desde el inicio del día indicado, en tiempo real. */
    public LiveData<Resultado<List<Orden>>> ordenesDesde(Date inicioDelDia) {
        return ordenes.escucharCreadasDesde(inicioDelDia);
    }

    /** Visitas que salieron desde el inicio del día indicado (cobros), en tiempo real. */
    public LiveData<Resultado<List<Visita>>> visitasTerminadasDesde(Date inicioDelDia) {
        return visitas.escucharTerminadasDesde(inicioDelDia);
    }

    /**
     * Totales del día: órdenes creadas hoy, ingresos (las de hoy que ya se ENTREGARON) y lo cobrado
     * en efectivo y con tarjeta. Una orden creada antes de medianoche y entregada después cuenta en
     * el día en que se pidió.
     */
    public static ResumenDia calcular(List<Orden> ordenesDelDia, List<Visita> visitasDelDia) {
        long cantidad = 0;
        long ingresos = 0;
        if (ordenesDelDia != null) {
            cantidad = ordenesDelDia.size();
            for (Orden o : ordenesDelDia) {
                if (o.getEstado() == EstadoOrden.ENTREGADA) {
                    ingresos += o.getTotalCentavos();
                }
            }
        }
        long[] cobros = sumarCobros(visitasDelDia);
        return new ResumenDia(cantidad, ingresos, cobros[0], cobros[1]);
    }

    /** Inicio de la jornada de hoy, 5:00 a.m. (para saber cuándo cambiar de día y volver a escuchar). */
    public static Date inicioDeHoy() {
        return Periodo.HOY.desde(System.currentTimeMillis());
    }

    /** Pide los totales al servidor una sola vez (sin escuchar cambios). */
    public void cargarTotales(ResultadoCallback<ResumenDia> callback) {
        Date hoy = Periodo.HOY.desde(System.currentTimeMillis());
        ordenes.contarCreadasDesde(hoy, conteo -> {
            if (!conteo.esExito()) {
                callback.alCompletar(Resultado.error(conteo.getError()));
                return;
            }
            ordenes.sumarIngresosDesde(hoy, suma -> {
                if (!suma.esExito()) {
                    callback.alCompletar(Resultado.error(suma.getError()));
                    return;
                }
                visitas.obtenerTerminadasDesde(hoy, terminadas -> {
                    if (!terminadas.esExito()) {
                        callback.alCompletar(Resultado.error(terminadas.getError()));
                        return;
                    }
                    long[] porForma = sumarCobros(terminadas.getDato());
                    callback.alCompletar(Resultado.exito(new ResumenDia(conteo.getDato(), suma.getDato(),
                            porForma[0], porForma[1])));
                });
            });
        });
    }

    /** Lo cobrado {efectivo, tarjeta} en centavos, de las visitas CERRADAS con forma de pago. */
    public static long[] sumarCobros(List<Visita> lista) {
        long[] total = new long[2];
        if (lista == null) {
            return total;
        }
        for (Visita v : lista) {
            if (v.getEstado() != EstadoVisita.CERRADA || v.getFormaPago() == null
                    || v.getTotalCobradoCentavos() == null) {
                continue;
            }
            total[v.getFormaPago() == FormaPago.EFECTIVO ? 0 : 1] += v.getTotalCobradoCentavos();
        }
        return total;
    }

    /** "5/10" */
    public static String textoMesasOcupadas(List<Mesa> lista) {
        if (lista == null) {
            return "0/0";
        }
        int ocupadas = 0;
        for (Mesa mesa : lista) {
            if (!mesa.estaLibre()) {
                ocupadas++;
            }
        }
        return ocupadas + "/" + lista.size();
    }
}
