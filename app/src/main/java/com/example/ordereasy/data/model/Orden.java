package com.example.ordereasy.data.model;

import com.example.ordereasy.data.enums.EstadoOrden;
import com.example.ordereasy.data.enums.Tiempo;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.ArrayList;
import java.util.List;

/**
 * Pedido de un cliente. Documento: ordenes/{id}.
 * Todas las horas las pone el servidor, no el teléfono.
 */
public class Orden {

    @DocumentId
    private String id;
    /** Número corto y secuencial que se muestra como "#128". */
    private long numero;
    private String visitaId;
    private String clienteUid;
    private int mesaNumero;
    private List<ItemOrden> items = new ArrayList<>();
    private long totalCentavos;
    private EstadoOrden estado = EstadoOrden.RECIBIDA;
    /** Tiempo del servicio (primer tiempo, plato fuerte o postre). Null en órdenes anteriores a este cambio. */
    private Tiempo tiempo;
    /** Lo indica la cocina al iniciar la preparación. Null mientras está RECIBIDA. */
    private Integer minutosEstimados;

    @ServerTimestamp
    private Timestamp horaCreacion;
    private Timestamp horaInicioPreparacion;
    private Timestamp horaLista;
    private Timestamp horaEntrega;

    /** Quién la preparó y quién la entregó. */
    private String cocineroUid;
    private String meseroUid;

    public Orden() {
    }

    /** Suma de los subtotales. Se usa al confirmar el pedido; nunca se toma el total que muestra la pantalla. */
    public static long calcularTotal(List<ItemOrden> items) {
        long total = 0;
        if (items != null) {
            for (ItemOrden item : items) {
                total += item.getPrecioCentavos() * item.getCantidad();
            }
        }
        return total;
    }

    /** Texto corto para las tarjetas de cocina y mesero: "2x Pupusas revueltas, 1x Horchata". */
    public String resumenItems() {
        StringBuilder sb = new StringBuilder();
        if (items != null) {
            for (ItemOrden item : items) {
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                sb.append(item.getCantidad()).append("x ").append(item.getNombre());
            }
        }
        return sb.toString();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public long getNumero() { return numero; }
    public void setNumero(long numero) { this.numero = numero; }

    public String getVisitaId() { return visitaId; }
    public void setVisitaId(String visitaId) { this.visitaId = visitaId; }

    public String getClienteUid() { return clienteUid; }
    public void setClienteUid(String clienteUid) { this.clienteUid = clienteUid; }

    public int getMesaNumero() { return mesaNumero; }
    public void setMesaNumero(int mesaNumero) { this.mesaNumero = mesaNumero; }

    public List<ItemOrden> getItems() { return items; }
    public void setItems(List<ItemOrden> items) { this.items = items; }

    public long getTotalCentavos() { return totalCentavos; }
    public void setTotalCentavos(long totalCentavos) { this.totalCentavos = totalCentavos; }

    public Tiempo getTiempo() { return tiempo; }
    public void setTiempo(Tiempo tiempo) { this.tiempo = tiempo; }

    public EstadoOrden getEstado() { return estado; }
    public void setEstado(EstadoOrden estado) { this.estado = estado; }

    public Integer getMinutosEstimados() { return minutosEstimados; }
    public void setMinutosEstimados(Integer minutosEstimados) { this.minutosEstimados = minutosEstimados; }

    public Timestamp getHoraCreacion() { return horaCreacion; }
    public void setHoraCreacion(Timestamp horaCreacion) { this.horaCreacion = horaCreacion; }

    public Timestamp getHoraInicioPreparacion() { return horaInicioPreparacion; }
    public void setHoraInicioPreparacion(Timestamp horaInicioPreparacion) { this.horaInicioPreparacion = horaInicioPreparacion; }

    public Timestamp getHoraLista() { return horaLista; }
    public void setHoraLista(Timestamp horaLista) { this.horaLista = horaLista; }

    public Timestamp getHoraEntrega() { return horaEntrega; }
    public void setHoraEntrega(Timestamp horaEntrega) { this.horaEntrega = horaEntrega; }

    public String getCocineroUid() { return cocineroUid; }
    public void setCocineroUid(String cocineroUid) { this.cocineroUid = cocineroUid; }

    public String getMeseroUid() { return meseroUid; }
    public void setMeseroUid(String meseroUid) { this.meseroUid = meseroUid; }
}
