package com.example.ordereasy.data.model;

import com.example.ordereasy.data.enums.EstadoVisita;
import com.example.ordereasy.data.enums.FormaPago;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;

/** Estancia de un cliente en una mesa. Documento: visitas/{id}. Puede tener varias órdenes. */
public class Visita {

    @DocumentId
    private String id;
    /** ID del documento de la mesa ("7"). */
    private String mesaId;
    private int mesaNumero;
    /** UID anónimo de Firebase Auth del cliente. */
    private String clienteUid;
    /** Código de mesa que envió el cliente. Las reglas lo comparan con codigosMesa/{numero}. */
    private String codigoUsado;
    @ServerTimestamp
    private Timestamp horaEntrada;
    private Timestamp horaSalida;
    private EstadoVisita estado = EstadoVisita.ACTIVA;
    /** Se usa al terminar la visita para comprobar que no llegó un pedido nuevo mientras tanto. */
    private int cantidadOrdenes;
    /**
     * Suma de lo que ya se le entregó. La sube el mesero al entregar cada orden (las reglas lo
     * verifican), así el cliente no puede terminar la visita sin pagar si ya consumió algo.
     */
    private long consumoCentavos;
    /** Cuándo el cliente pidió la cuenta. */
    private Timestamp horaCuenta;
    /** Total cobrado (se fija al cobrar). */
    private Long totalCobradoCentavos;
    private FormaPago formaPago;
    /** UID del mesero o admin que cobró. */
    private String cobradoPor;

    public Visita() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getMesaId() { return mesaId; }
    public void setMesaId(String mesaId) { this.mesaId = mesaId; }

    public int getMesaNumero() { return mesaNumero; }
    public void setMesaNumero(int mesaNumero) { this.mesaNumero = mesaNumero; }

    public String getClienteUid() { return clienteUid; }
    public void setClienteUid(String clienteUid) { this.clienteUid = clienteUid; }

    public String getCodigoUsado() { return codigoUsado; }
    public void setCodigoUsado(String codigoUsado) { this.codigoUsado = codigoUsado; }

    public Timestamp getHoraEntrada() { return horaEntrada; }
    public void setHoraEntrada(Timestamp horaEntrada) { this.horaEntrada = horaEntrada; }

    public Timestamp getHoraSalida() { return horaSalida; }
    public void setHoraSalida(Timestamp horaSalida) { this.horaSalida = horaSalida; }

    public EstadoVisita getEstado() { return estado; }
    public void setEstado(EstadoVisita estado) { this.estado = estado; }

    public int getCantidadOrdenes() { return cantidadOrdenes; }
    public void setCantidadOrdenes(int cantidadOrdenes) { this.cantidadOrdenes = cantidadOrdenes; }

    public long getConsumoCentavos() { return consumoCentavos; }
    public void setConsumoCentavos(long consumoCentavos) { this.consumoCentavos = consumoCentavos; }

    public Timestamp getHoraCuenta() { return horaCuenta; }
    public void setHoraCuenta(Timestamp horaCuenta) { this.horaCuenta = horaCuenta; }

    public Long getTotalCobradoCentavos() { return totalCobradoCentavos; }
    public void setTotalCobradoCentavos(Long totalCobradoCentavos) { this.totalCobradoCentavos = totalCobradoCentavos; }

    public FormaPago getFormaPago() { return formaPago; }
    public void setFormaPago(FormaPago formaPago) { this.formaPago = formaPago; }

    public String getCobradoPor() { return cobradoPor; }
    public void setCobradoPor(String cobradoPor) { this.cobradoPor = cobradoPor; }
}
