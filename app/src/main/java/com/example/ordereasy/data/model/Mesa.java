package com.example.ordereasy.data.model;

import com.example.ordereasy.data.enums.EstadoMesa;
import com.example.ordereasy.util.Constantes;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentId;

/**
 * Mesa del restaurante. Documento: mesas/{numero}.
 * El ID del documento es el número de mesa ("7"), así no puede haber dos mesas con el mismo número.
 * El código secreto de la mesa NO está aquí: vive en codigosMesa/{numero}, que los clientes no pueden leer.
 *
 * ocupadaDesde y tienePedidos permiten saber si la visita actual está abandonada sin tener que
 * leer la visita de otro cliente (que contiene el código de la mesa).
 */
public class Mesa {

    @DocumentId
    private String id;
    private int numero;
    private EstadoMesa estado = EstadoMesa.LIBRE;
    /** ID de la visita que ocupa la mesa, o null si está libre. */
    private String visitaActivaId;
    /** Hora del servidor en que se ocupó. Null si está libre. */
    private Timestamp ocupadaDesde;
    /** Si la visita actual ya hizo al menos un pedido. */
    private boolean tienePedidos;

    public Mesa() {
    }

    public Mesa(int numero) {
        this.numero = numero;
        this.estado = EstadoMesa.LIBRE;
    }

    public boolean estaLibre() {
        return estado == EstadoMesa.LIBRE;
    }

    /**
     * La mesa está ocupada por una visita abandonada: sin pedidos y ocupada hace
     * {@link Constantes#MINUTOS_VISITA_ABANDONADA} minutos o más. Otro cliente puede ocuparla.
     */
    public boolean estaAbandonada(long ahoraMillis) {
        Long desde = ocupadaDesde == null ? null : ocupadaDesde.toDate().getTime();
        return estaAbandonada(estado, tienePedidos, desde, ahoraMillis);
    }

    /** Misma regla en forma pura (sin tipos de Firebase), para pruebas unitarias. */
    public static boolean estaAbandonada(EstadoMesa estado, boolean tienePedidos,
                                         Long ocupadaDesdeMillis, long ahoraMillis) {
        if (estado != EstadoMesa.OCUPADA || tienePedidos || ocupadaDesdeMillis == null) {
            return false;
        }
        return ahoraMillis - ocupadaDesdeMillis >= Constantes.MINUTOS_VISITA_ABANDONADA * 60_000L;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public EstadoMesa getEstado() { return estado; }
    public void setEstado(EstadoMesa estado) { this.estado = estado; }

    public String getVisitaActivaId() { return visitaActivaId; }
    public void setVisitaActivaId(String visitaActivaId) { this.visitaActivaId = visitaActivaId; }

    public Timestamp getOcupadaDesde() { return ocupadaDesde; }
    public void setOcupadaDesde(Timestamp ocupadaDesde) { this.ocupadaDesde = ocupadaDesde; }

    public boolean isTienePedidos() { return tienePedidos; }
    public void setTienePedidos(boolean tienePedidos) { this.tienePedidos = tienePedidos; }
}
