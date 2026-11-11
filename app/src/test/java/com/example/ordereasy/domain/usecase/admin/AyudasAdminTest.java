package com.example.ordereasy.domain.usecase.admin;

import static org.junit.Assert.assertEquals;

import com.example.ordereasy.data.enums.EstadoMesa;
import com.example.ordereasy.data.enums.EstadoOrden;
import com.example.ordereasy.data.enums.EstadoVisita;
import com.example.ordereasy.data.enums.FormaPago;
import com.example.ordereasy.data.model.Mesa;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.model.Visita;
import com.example.ordereasy.domain.usecase.mesero.ObtenerCuentasPorCobrar;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class AyudasAdminTest {

    private static Mesa mesa(int numero, EstadoMesa estado) {
        Mesa m = new Mesa(numero);
        m.setEstado(estado);
        return m;
    }

    @Test
    public void mesasOcupadasSobreElTotal() {
        List<Mesa> mesas = Arrays.asList(mesa(1, EstadoMesa.LIBRE), mesa(2, EstadoMesa.OCUPADA),
                mesa(3, EstadoMesa.OCUPADA), mesa(4, EstadoMesa.LIBRE));
        assertEquals("2/4", ObtenerResumenDelDia.textoMesasOcupadas(mesas));
        assertEquals("0/0", ObtenerResumenDelDia.textoMesasOcupadas(Collections.emptyList()));
    }

    @Test
    public void siguienteNumeroDeMesa() {
        assertEquals(1, GestionarMesas.siguienteNumero(Collections.emptyList()));
        assertEquals(9, GestionarMesas.siguienteNumero(Arrays.asList(
                mesa(1, EstadoMesa.LIBRE), mesa(8, EstadoMesa.LIBRE), mesa(3, EstadoMesa.LIBRE))));
    }

    private static Visita visita(EstadoVisita estado, FormaPago forma, Long total) {
        Visita v = new Visita();
        v.setEstado(estado);
        v.setFormaPago(forma);
        v.setTotalCobradoCentavos(total);
        return v;
    }

    @Test
    public void cobrosDelDiaPorFormaDePago() {
        List<Visita> visitas = Arrays.asList(
                visita(EstadoVisita.CERRADA, FormaPago.EFECTIVO, 1200L),
                visita(EstadoVisita.CERRADA, FormaPago.TARJETA, 925L),
                visita(EstadoVisita.CERRADA, FormaPago.EFECTIVO, 300L),
                visita(EstadoVisita.CANCELADA, null, null),
                visita(EstadoVisita.CERRADA, null, 500L)); // visita vieja, sin forma de pago
        long[] cobros = ObtenerResumenDelDia.sumarCobros(visitas);
        assertEquals(1500, cobros[0]);
        assertEquals(925, cobros[1]);
        assertEquals(0, ObtenerResumenDelDia.sumarCobros(null)[0]);
    }

    @Test
    public void textosDeCuentasPorCobrar() {
        assertEquals("Cuentas", ObtenerCuentasPorCobrar.textoBoton(Collections.emptyList()));
        assertEquals("Cuentas · 2", ObtenerCuentasPorCobrar.textoBoton(Arrays.asList(new Visita(), new Visita())));
        assertEquals("Pidió la cuenta hace un momento", ObtenerCuentasPorCobrar.textoEspera(new Visita(), 0));
    }

    private static Orden orden(EstadoOrden estado, long total) {
        Orden o = new Orden();
        o.setEstado(estado);
        o.setTotalCentavos(total);
        return o;
    }

    @Test
    public void totalesDelDiaEnVivo() {
        List<Orden> ordenes = Arrays.asList(
                orden(EstadoOrden.ENTREGADA, 925),
                orden(EstadoOrden.ENTREGADA, 300),
                orden(EstadoOrden.COCINANDO, 450),
                orden(EstadoOrden.CANCELADA, 1000));
        ResumenDia r = ObtenerResumenDelDia.calcular(ordenes,
                Collections.singletonList(visita(EstadoVisita.CERRADA, FormaPago.TARJETA, 1225L)));
        assertEquals(4, r.getOrdenesHoy());
        assertEquals(1225, r.getIngresosCentavos());
        assertEquals(0, r.getEfectivoCentavos());
        assertEquals(1225, r.getTarjetaCentavos());
        assertEquals(0, ObtenerResumenDelDia.calcular(null, null).getOrdenesHoy());
    }
}
