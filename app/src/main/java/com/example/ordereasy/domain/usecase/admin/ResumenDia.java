package com.example.ordereasy.domain.usecase.admin;

/** Tarjetas "Órdenes hoy" e "Ingresos hoy" del panel principal, con lo cobrado por forma de pago. */
public class ResumenDia {

    private final long ordenesHoy;
    private final long ingresosCentavos;
    private final long efectivoCentavos;
    private final long tarjetaCentavos;

    public ResumenDia(long ordenesHoy, long ingresosCentavos) {
        this(ordenesHoy, ingresosCentavos, 0, 0);
    }

    public ResumenDia(long ordenesHoy, long ingresosCentavos, long efectivoCentavos, long tarjetaCentavos) {
        this.ordenesHoy = ordenesHoy;
        this.ingresosCentavos = ingresosCentavos;
        this.efectivoCentavos = efectivoCentavos;
        this.tarjetaCentavos = tarjetaCentavos;
    }

    public long getOrdenesHoy() {
        return ordenesHoy;
    }

    /** Solo órdenes ENTREGADAS hoy (lo consumido, se haya cobrado ya o no). */
    public long getIngresosCentavos() {
        return ingresosCentavos;
    }

    /** Cuentas cobradas hoy en efectivo. */
    public long getEfectivoCentavos() {
        return efectivoCentavos;
    }

    /** Cuentas cobradas hoy con tarjeta. */
    public long getTarjetaCentavos() {
        return tarjetaCentavos;
    }
}
