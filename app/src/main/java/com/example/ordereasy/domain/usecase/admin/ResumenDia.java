package com.example.ordereasy.domain.usecase.admin;

/** Tarjetas "Órdenes hoy" e "Ingresos hoy" del panel principal. */
public class ResumenDia {

    private final long ordenesHoy;
    private final long ingresosCentavos;

    public ResumenDia(long ordenesHoy, long ingresosCentavos) {
        this.ordenesHoy = ordenesHoy;
        this.ingresosCentavos = ingresosCentavos;
    }

    public long getOrdenesHoy() {
        return ordenesHoy;
    }

    /** Solo órdenes ENTREGADAS hoy. */
    public long getIngresosCentavos() {
        return ingresosCentavos;
    }
}
